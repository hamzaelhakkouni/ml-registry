package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.config.HateoasUtils;
import com.inpt.mlregistry.config.LocaleDateFormatter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.MessageSource;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RestController
@Tag(name = "Root", description = "Point d'entrée HATEOAS de l'API (Niveau 3 de Richardson)")
public class ApiRootController {

    private final MessageSource messageSource;

    public ApiRootController(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Operation(summary = "Point d'entrée de l'API (v1 / défaut)",
            description = "Retourne les liens hypermédias vers les ressources principales (users, models, evaluations, Swagger UI, OpenAPI).")
    @GetMapping(value = {"/api", "/api/v1"}, produces = {
            MediaType.APPLICATION_JSON_VALUE,
            "application/hal+json",
            MediaType.APPLICATION_XML_VALUE,
            "text/csv"
    })
    public ResponseEntity<EntityModel<Map<String, Object>>> rootV1() {
        return buildRootResponse("v1", "/api/v1");
    }

    @Operation(summary = "Point d'entrée de l'API (v2 via URI)")
    @GetMapping(value = "/api/v2", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            "application/hal+json",
            MediaType.APPLICATION_XML_VALUE,
            "text/csv"
    })
    public ResponseEntity<EntityModel<Map<String, Object>>> rootV2Uri() {
        return buildRootResponse("v2", "/api/v2");
    }

    @Operation(summary = "Point d'entrée de l'API (v2 via en-tête X-API-Version)")
    @GetMapping(value = "/api", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE,
            "application/hal+json",
            MediaType.APPLICATION_XML_VALUE,
            "text/csv"
    })
    public ResponseEntity<EntityModel<Map<String, Object>>> rootV2Header(
            @Parameter(description = "Version de l'API (2)", example = "2")
            @org.springframework.web.bind.annotation.RequestHeader("X-API-Version") String apiVersion) {
        return buildRootResponse("v2", "/api/v2");
    }

    private ResponseEntity<EntityModel<Map<String, Object>>> buildRootResponse(String version, String prefix) {
        Locale locale = LocaleDateFormatter.currentLocale();
        String base = HateoasUtils.baseUrl();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", messageSource.getMessage("api.title", null, locale));
        body.put("description", messageSource.getMessage("api.description", null, locale));
        body.put("message", messageSource.getMessage("api.entry.message", null, locale));
        body.put("version", version);
        body.put("language", locale.getLanguage());
        body.put("timestamp", LocaleDateFormatter.formatDateTime(LocalDateTime.now(), locale));

        EntityModel<Map<String, Object>> resource = EntityModel.of(body);
        resource.add(Link.of(base + prefix, "self"));
        resource.add(Link.of(base + prefix + "/users", "users"));
        resource.add(Link.of(base + prefix + "/models", "models"));
        resource.add(Link.of(base + prefix + "/evaluations", "evaluations"));
        resource.add(Link.of(base + "/api/v1", "version-v1"));
        resource.add(Link.of(base + "/api/v2", "version-v2"));
        resource.add(Link.of(base + "/swagger-ui.html", "swagger-ui"));
        resource.add(Link.of(base + "/v3/api-docs", "openapi-spec"));

        return ResponseEntity.ok()
                .header("X-API-Version", version.substring(1))
                .body(resource);
    }
}
