package com.inpt.mlregistry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MlRegistryApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void rootEntryPointContainsHateoasLinks() throws Exception {
        mockMvc.perform(get("/api"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "1"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists())
                .andExpect(jsonPath("$._links.models.href").exists())
                .andExpect(jsonPath("$._links.evaluations.href").exists())
                .andExpect(jsonPath("$._links.swagger-ui.href").exists());
    }

    @Test
    void modelsPaginationSortFilterAndSearchWork() throws Exception {
        mockMvc.perform(get("/api/models")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "name")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size", is(2)))
                .andExpect(jsonPath("$.page.totalElements", is(5)))
                .andExpect(jsonPath("$._embedded.modelPreviewDTOList[0].name", is("Diabetes Prediction")))
                .andExpect(jsonPath("$._links.next.href").exists());

        mockMvc.perform(get("/api/models").param("framework", "pytorch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.modelPreviewDTOList", hasSize(2)));

        mockMvc.perform(get("/api/models").param("metric", "f1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.modelPreviewDTOList", hasSize(2)));

        mockMvc.perform(get("/api/models").param("search", "prediction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.modelPreviewDTOList", hasSize(2)));
    }

    @Test
    void apiVersioningWorksByUriAndHeader() throws Exception {
        mockMvc.perform(get("/api/v1/models"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "1"))
                .andExpect(jsonPath("$._embedded.modelPreviewDTOList").exists());

        mockMvc.perform(get("/api/v2/models"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "2"))
                .andExpect(jsonPath("$._embedded.modelV2DTOList[0].apiVersion", is("v2")))
                .andExpect(jsonPath("$._embedded.modelV2DTOList[0].evaluationCount").exists())
                .andExpect(jsonPath("$._embedded.modelV2DTOList[0].bestMetrics").exists());

        mockMvc.perform(get("/api/models").header("X-API-Version", "2"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-API-Version", "2"))
                .andExpect(jsonPath("$._embedded.modelV2DTOList[0].apiVersion", is("v2")));
    }

    @Test
    void contentNegotiationSupportsJsonXmlAndCsvWithQualityFactors() throws Exception {
        mockMvc.perform(get("/api/models")
                        .header("Accept", "application/xml;q=0.9, application/json;q=0.5"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/xml"));

        mockMvc.perform(get("/api/models")
                        .header("Accept", "text/csv;q=0.9, application/json;q=0.4"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        mockMvc.perform(get("/api/models")
                        .header("Accept", "application/json;q=0.9, application/xml;q=0.5"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }

    @Test
    void corsAllowsConfiguredOriginAndRejectsUnknownOrigin() throws Exception {
        mockMvc.perform(options("/api/models")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));

        mockMvc.perform(get("/api/models")
                        .header("Origin", "http://evil.example.com"))
                .andExpect(status().isForbidden());
    }

    @Test
    void httpCachingHeadersAndConditionalNotModifiedWork() throws Exception {
        MvcResult first = mockMvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Cache-Control"))
                .andExpect(header().exists("ETag"))
                .andExpect(header().exists("Last-Modified"))
                .andExpect(header().exists("Expires"))
                .andExpect(header().exists("Vary"))
                .andReturn();

        String etag = first.getResponse().getHeader("ETag");
        mockMvc.perform(get("/api/models").header("If-None-Match", etag))
                .andExpect(status().isNotModified());

        String lastMod = first.getResponse().getHeader("Last-Modified");
        mockMvc.perform(get("/api/models").header("If-Modified-Since", lastMod))
                .andExpect(status().isNotModified());
    }

    @Test
    void compressionNegotiatesGzipAndDeflateWithQualityFactors() throws Exception {
        mockMvc.perform(get("/api/models")
                        .header("Accept-Encoding", "gzip;q=0.9, deflate;q=0.5"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Encoding", "gzip"));

        mockMvc.perform(get("/api/models")
                        .header("Accept-Encoding", "gzip;q=0.5, deflate;q=0.9"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Encoding", "deflate"));

        mockMvc.perform(get("/api/models")
                        .header("Accept-Encoding", "gzip;q=0, deflate;q=0"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Content-Encoding"));
    }

    @Test
    void internationalizationSwitchesLanguageAndDateFormats() throws Exception {
        mockMvc.perform(get("/api").header("Accept-Language", "fr"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Language", "fr"))
                .andExpect(jsonPath("$.language", is("fr")))
                .andExpect(jsonPath("$.message", containsString("Bienvenue")));

        mockMvc.perform(get("/api").header("Accept-Language", "en;q=0.9, fr;q=0.5"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Language", "en"))
                .andExpect(jsonPath("$.language", is("en")))
                .andExpect(jsonPath("$.message", containsString("Welcome")));

        mockMvc.perform(get("/api/users").param("size", "1").header("Accept-Language", "fr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.userList[0].dateOfBirth", matchesPattern("\\d{2}/\\d{2}/\\d{4}")));

        mockMvc.perform(get("/api/users").param("size", "1").header("Accept-Language", "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.userList[0].registerDate", matchesPattern(".*(AM|PM)$")));
    }

    @Test
    void openApiDocsEndpointWorks() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi", startsWith("3.0.")))
                .andExpect(jsonPath("$.info.title", is("ML Registry REST API")));
    }
}
