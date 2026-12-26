package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.config.HateoasUtils;
import com.inpt.mlregistry.dto.EvaluationCreateDTO;
import com.inpt.mlregistry.dto.EvaluationV2DTO;
import com.inpt.mlregistry.model.Evaluation;
import com.inpt.mlregistry.service.EvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Tag(name = "Evaluations", description = "Gestion des évaluations de modèles ML avec pagination, tri, filtrage, recherche, HATEOAS et versionnement (v1 & v2)")
public class EvaluationController {

    private final EvaluationService ev;

    public EvaluationController(EvaluationService e) {
        this.ev = e;
    }

    @Operation(summary = "Lister les évaluations (v1 / défaut)",
            description = "Supporte pagination, tri, filtrage (metric, datasetName, minValue, maxValue, modelId, authorId) et recherche (comment, datasetName, metric).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste paginée retournée"),
            @ApiResponse(responseCode = "304", description = "Non modifié (cache HTTP)"),
            @ApiResponse(responseCode = "400", description = "Paramètre de tri invalide")
    })
    @GetMapping(value = {"/api/evaluations", "/api/v1/evaluations"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<Evaluation>>> getAllEvaluation(
            @Parameter(description = "Numéro de page (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1-100)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Champ de tri : publishDate, metric, value, datasetName")
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @Parameter(description = "Direction : asc ou desc") @RequestParam(defaultValue = "desc") String direction,
            @Parameter(description = "Filtre par métrique (ex: accuracy, f1, auc, rmse, mae)")
            @RequestParam(required = false) String metric,
            @Parameter(description = "Filtre par dataset") @RequestParam(required = false) String datasetName,
            @Parameter(description = "Valeur minimale") @RequestParam(required = false) Float minValue,
            @Parameter(description = "Valeur maximale") @RequestParam(required = false) Float maxValue,
            @Parameter(description = "Filtre par ID modèle") @RequestParam(required = false) String modelId,
            @Parameter(description = "Filtre par ID auteur") @RequestParam(required = false) String authorId,
            @Parameter(description = "Recherche sur commentaire, dataset ou métrique") @RequestParam(required = false) String search) {

        Page<Evaluation> evaluations = ev.getAllEvaluation(
                page, size, sortBy, direction, metric, datasetName, minValue, maxValue, modelId, authorId, search);
        return ResponseEntity.ok().header("X-API-Version", "1")
                .body(HateoasUtils.toPagedModel(evaluations, item -> toEvalV1Model(item, "/api/v1")));
    }

    @Operation(summary = "Lister les évaluations (v2 via URI)",
            description = "Format enrichi v2 avec modelId, modelName, modelFramework et author compact.")
    @GetMapping(value = "/api/v2/evaluations", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<EvaluationV2DTO>>> getAllEvaluationV2Uri(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String metric,
            @RequestParam(required = false) String datasetName,
            @RequestParam(required = false) Float minValue,
            @RequestParam(required = false) Float maxValue,
            @RequestParam(required = false) String modelId,
            @RequestParam(required = false) String authorId,
            @RequestParam(required = false) String search) {

        Page<EvaluationV2DTO> evaluations = ev.getAllEvaluationV2(
                page, size, sortBy, direction, metric, datasetName, minValue, maxValue, modelId, authorId, search);
        return ResponseEntity.ok().header("X-API-Version", "2")
                .body(HateoasUtils.toPagedModel(evaluations, item -> toEvalV2Model(item, "/api/v2")));
    }

    @Operation(summary = "Lister les évaluations (v2 via en-tête X-API-Version: 2)")
    @GetMapping(value = "/api/evaluations", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<EvaluationV2DTO>>> getAllEvaluationV2Header(
            @RequestHeader("X-API-Version") String apiVersion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String metric,
            @RequestParam(required = false) String datasetName,
            @RequestParam(required = false) Float minValue,
            @RequestParam(required = false) Float maxValue,
            @RequestParam(required = false) String modelId,
            @RequestParam(required = false) String authorId,
            @RequestParam(required = false) String search) {

        Page<EvaluationV2DTO> evaluations = ev.getAllEvaluationV2(
                page, size, sortBy, direction, metric, datasetName, minValue, maxValue, modelId, authorId, search);
        return ResponseEntity.ok().header("X-API-Version", "2")
                .body(HateoasUtils.toPagedModel(evaluations, item -> toEvalV2Model(item, "/api/v2")));
    }

    @Operation(summary = "Récupérer une évaluation par ID (v1 / défaut)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Évaluation trouvée"),
            @ApiResponse(responseCode = "404", description = "Évaluation introuvable")
    })
    @GetMapping(value = {"/api/evaluations/{id}", "/api/v1/evaluations/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<Evaluation>> getEvaluationById(@PathVariable String id) {
        Evaluation eval = ev.getEvaluationById(id);
        return ResponseEntity.ok().header("X-API-Version", "1").body(toEvalV1Model(eval, "/api/v1"));
    }

    @Operation(summary = "Récupérer une évaluation par ID (v2 via URI)")
    @GetMapping(value = "/api/v2/evaluations/{id}", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<EvaluationV2DTO>> getEvaluationByIdV2Uri(@PathVariable String id) {
        EvaluationV2DTO eval = ev.getEvaluationV2ById(id);
        return ResponseEntity.ok().header("X-API-Version", "2").body(toEvalV2Model(eval, "/api/v2"));
    }

    @Operation(summary = "Récupérer une évaluation par ID (v2 via en-tête X-API-Version: 2)")
    @GetMapping(value = "/api/evaluations/{id}", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<EvaluationV2DTO>> getEvaluationByIdV2Header(
            @RequestHeader("X-API-Version") String apiVersion,
            @PathVariable String id) {
        EvaluationV2DTO eval = ev.getEvaluationV2ById(id);
        return ResponseEntity.ok().header("X-API-Version", "2").body(toEvalV2Model(eval, "/api/v2"));
    }

    @Operation(summary = "Lister les évaluations d'un modèle")
    @GetMapping(value = {"/api/evaluations/models/{id}", "/api/v1/evaluations/models/{id}", "/api/v2/evaluations/models/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<Evaluation>>> getEvaluationByModel(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Page<Evaluation> evaluations = ev.getAllEvaluationByModel(page, size, id, sortBy, direction);
        return ResponseEntity.ok().header("X-API-Version", "1")
                .body(HateoasUtils.toPagedModel(evaluations, item -> toEvalV1Model(item, "/api/v1")));
    }

    @Operation(summary = "Lister les évaluations d'un utilisateur")
    @GetMapping(value = {"/api/evaluations/users/{id}", "/api/v1/evaluations/users/{id}", "/api/v2/evaluations/users/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<Evaluation>>> getEvaluationByUser(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Page<Evaluation> evaluations = ev.getAllEvaluationByUser(page, size, id, sortBy, direction);
        return ResponseEntity.ok().header("X-API-Version", "1")
                .body(HateoasUtils.toPagedModel(evaluations, item -> toEvalV1Model(item, "/api/v1")));
    }

    @Operation(summary = "Créer une évaluation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Évaluation créée"),
            @ApiResponse(responseCode = "400", description = "Champs obligatoires manquants"),
            @ApiResponse(responseCode = "404", description = "Auteur ou modèle introuvable")
    })
    @PostMapping(value = {"/api/evaluations", "/api/v1/evaluations", "/api/v2/evaluations"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<Evaluation>> createEvaluation(@RequestBody EvaluationCreateDTO evc) {
        Evaluation created = ev.createEvaluation(evc);
        URI location = URI.create(HateoasUtils.baseUrl() + "/api/v1/evaluations/" + created.getId());
        return ResponseEntity.created(location).header("X-API-Version", "1").body(toEvalV1Model(created, "/api/v1"));
    }

    @Operation(summary = "Supprimer une évaluation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Évaluation supprimée"),
            @ApiResponse(responseCode = "404", description = "Évaluation introuvable")
    })
    @DeleteMapping(value = {"/api/evaluations/{id}", "/api/v1/evaluations/{id}", "/api/v2/evaluations/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<Map<String, String>>> deleteEvaluation(@PathVariable String id) {
        String message = ev.deleteEvaluation(id);
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("id", id);
        payload.put("message", message);
        EntityModel<Map<String, String>> resource = EntityModel.of(payload);
        resource.add(Link.of(HateoasUtils.baseUrl() + "/api/v1/evaluations", "collection"));
        return ResponseEntity.ok().header("X-API-Version", "1").body(resource);
    }

    private EntityModel<Evaluation> toEvalV1Model(Evaluation item, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<Evaluation> model = EntityModel.of(item);
        model.add(Link.of(base + prefix + "/evaluations/" + item.getId(), "self"));
        model.add(Link.of(base + prefix + "/evaluations", "collection"));
        if (item.getModel() != null && item.getModel().getId() != null) {
            model.add(Link.of(base + prefix + "/models/" + item.getModel().getId(), "model"));
        }
        if (item.getAuthor() != null && item.getAuthor().getId() != null) {
            model.add(Link.of(base + prefix + "/users/" + item.getAuthor().getId(), "author"));
        }
        model.add(HateoasUtils.typedLink(base + prefix + "/evaluations/" + item.getId(), "delete", "DELETE"));
        return model;
    }

    private EntityModel<EvaluationV2DTO> toEvalV2Model(EvaluationV2DTO item, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<EvaluationV2DTO> model = EntityModel.of(item);
        model.add(Link.of(base + prefix + "/evaluations/" + item.getId(), "self"));
        model.add(Link.of(base + prefix + "/evaluations", "collection"));
        if (item.getModelId() != null) {
            model.add(Link.of(base + prefix + "/models/" + item.getModelId(), "model"));
        }
        if (item.getAuthor() != null && item.getAuthor().getId() != null) {
            model.add(Link.of(base + prefix + "/users/" + item.getAuthor().getId(), "author"));
        }
        model.add(HateoasUtils.typedLink(base + prefix + "/evaluations/" + item.getId(), "delete", "DELETE"));
        return model;
    }
}
