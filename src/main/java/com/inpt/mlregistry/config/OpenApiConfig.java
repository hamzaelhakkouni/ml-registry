package com.inpt.mlregistry.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mlRegistryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ML Registry REST API")
                        .version("2.0.0")
                        .description("""
                                API REST enrichie pour le registre de modèles Machine Learning (Master Data et IA - INPT).

                                Fonctionnalités avancées :
                                - Pagination, tri, filtrage (framework, tag, owner, downloads, métrique...) et recherche
                                - Versionnement de l'API via 2 techniques : URI (`/api/v1/...`, `/api/v2/...`) et en-tête HTTP (`X-API-Version: 1` ou `2`)
                                - Négociation de contenu (`Accept` avec coefficients `q`) : `application/json`, `application/hal+json`, `application/xml`, `text/csv`
                                - Politique CORS explicite (origines autorisées configurables)
                                - Mise en cache HTTP (`Cache-Control`, `ETag`/`If-None-Match`, `Last-Modified`/`If-Modified-Since`, `Expires`, `Vary`)
                                - Compression HTTP GET (`Accept-Encoding` avec coefficients `q`) : `gzip`, `deflate`
                                - Internationalisation (`Accept-Language: fr|en` ou `?lang=fr|en`) incluant le format des dates
                                - Niveau 3 de Richardson (HATEOAS) avec liens `_links`
                                """)
                        .contact(new Contact()
                                .name("Hamza El Hakkouni")
                                .url("https://github.com/hamzaelhakkouni/ml-registry"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local server")
                ))
                .tags(List.of(
                        new Tag().name("Root").description("Point d'entrée HATEOAS de l'API"),
                        new Tag().name("Users").description("Gestion des utilisateurs (v1 & v2)"),
                        new Tag().name("Models").description("Gestion des modèles ML (v1 & v2)"),
                        new Tag().name("Evaluations").description("Gestion des évaluations de modèles (v1 & v2)")
                ));
    }
}
