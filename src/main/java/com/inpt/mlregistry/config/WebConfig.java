package com.inpt.mlregistry.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    public static final MediaType MEDIA_TYPE_CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);
    public static final MediaType MEDIA_TYPE_HAL_JSON = new MediaType("application", "hal+json");

    @Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:4200,http://localhost:5173}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders(
                        "Authorization",
                        "Content-Type",
                        "Accept",
                        "Accept-Language",
                        "Accept-Encoding",
                        "X-API-Version",
                        "If-None-Match",
                        "If-Modified-Since"
                )
                .exposedHeaders(
                        "ETag",
                        "Last-Modified",
                        "Cache-Control",
                        "Expires",
                        "Vary",
                        "Content-Language",
                        "Content-Encoding",
                        "X-API-Version",
                        "Location"
                )
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
                .favorParameter(false)
                .ignoreAcceptHeader(false)
                .defaultContentType(MediaType.APPLICATION_JSON)
                .mediaType("json", MediaType.APPLICATION_JSON)
                .mediaType("hal", MEDIA_TYPE_HAL_JSON)
                .mediaType("xml", MediaType.APPLICATION_XML)
                .mediaType("csv", MEDIA_TYPE_CSV);
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Insert CSV converter near the front (after standard string/byte converters)
        converters.add(new CsvHttpMessageConverter());
    }

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver() {
            @Override
            public Locale resolveLocale(HttpServletRequest request) {
                String langParam = request.getParameter("lang");
                if (langParam != null && !langParam.isBlank()) {
                    Locale requested = Locale.forLanguageTag(langParam.trim());
                    if ("en".equalsIgnoreCase(requested.getLanguage())) {
                        return Locale.ENGLISH;
                    }
                    if ("fr".equalsIgnoreCase(requested.getLanguage())) {
                        return Locale.FRENCH;
                    }
                }
                return super.resolveLocale(request);
            }
        };
        resolver.setDefaultLocale(Locale.FRENCH);
        resolver.setSupportedLocales(List.of(Locale.FRENCH, Locale.ENGLISH));
        return resolver;
    }
}
