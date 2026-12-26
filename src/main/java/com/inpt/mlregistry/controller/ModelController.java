package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.config.HateoasUtils;
import com.inpt.mlregistry.dto.ModelCreateDTO;
import com.inpt.mlregistry.dto.ModelFullDTO;
import com.inpt.mlregistry.dto.ModelPreviewDTO;
import com.inpt.mlregistry.dto.ModelV2DTO;
import com.inpt.mlregistry.service.ModelService;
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
@Tag(name = "Models", description = "Gestion des modèles ML avec pagination, tri, filtrage (framework, tag, métrique, owner, downloads), recherche, HATEOAS et versionnement (v1 & v2)")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService m) {
        this.modelService = m;
    }

    @Operation(summary = "Lister les modèles ML (v1 / défaut)",
            description = "Supporte pagination, tri, filtrage (framework, tag, ownerId, minDownloads, metric, minMetricValue) et recherche (nom ou description). Versionnement via /api/v1/models ou en-tête X-API-Version: 1.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste paginée retournée"),
            @ApiResponse(responseCode = "304", description = "Non modifié (cache HTTP)"),
            @ApiResponse(responseCode = "400", description = "Paramètre de tri invalide")
    })
    @GetMapping(value = {"/api/models", "/api/v1/models"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<ModelPreviewDTO>>> getAllModels(
            @Parameter(description = "Numéro de page (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1-100)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Champ de tri : publishDate, name, framework, version, downloads")
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @Parameter(description = "Direction : asc ou desc") @RequestParam(defaultValue = "desc") String direction,
            @Parameter(description = "Filtre par framework (ex: pytorch, sklearn, tensorflow, xgboost)")
            @RequestParam(required = false) String framework,
            @Parameter(description = "Filtre par tag") @RequestParam(required = false) String tag,
            @Parameter(description = "Filtre par identifiant du propriétaire") @RequestParam(required = false) String ownerId,
            @Parameter(description = "Nombre minimal de téléchargements") @RequestParam(required = false) Integer minDownloads,
            @Parameter(description = "Filtre par métrique d'évaluation (ex: accuracy, f1, auc, rmse, mae)")
            @RequestParam(required = false) String metric,
            @Parameter(description = "Valeur minimale pour la métrique") @RequestParam(required = false) Float minMetricValue,
            @Parameter(description = "Recherche sur le nom ou la description") @RequestParam(required = false) String search) {

        Page<ModelPreviewDTO> m = modelService.getAllModels(
                page, size, sortBy, direction, framework, tag, ownerId, minDownloads, metric, minMetricValue, search);
        PagedModel<EntityModel<ModelPreviewDTO>> paged = HateoasUtils.toPagedModel(m, dto -> toPreviewModel(dto, "/api/v1"));
        return ResponseEntity.ok().header("X-API-Version", "1").body(paged);
    }

    @Operation(summary = "Lister les modèles ML (v2 via URI)",
            description = "Format enrichi v2 incluant apiVersion, description complète, evaluationCount et bestMetrics.")
    @GetMapping(value = "/api/v2/models", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<ModelV2DTO>>> getAllModelsV2Uri(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String framework,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) Integer minDownloads,
            @RequestParam(required = false) String metric,
            @RequestParam(required = false) Float minMetricValue,
            @RequestParam(required = false) String search) {

        Page<ModelV2DTO> m = modelService.getAllModelsV2(
                page, size, sortBy, direction, framework, tag, ownerId, minDownloads, metric, minMetricValue, search);
        PagedModel<EntityModel<ModelV2DTO>> paged = HateoasUtils.toPagedModel(m, dto -> toV2Model(dto, "/api/v2"));
        return ResponseEntity.ok().header("X-API-Version", "2").body(paged);
    }

    @Operation(summary = "Lister les modèles ML (v2 via en-tête X-API-Version: 2)")
    @GetMapping(value = "/api/models", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<ModelV2DTO>>> getAllModelsV2Header(
            @RequestHeader("X-API-Version") String apiVersion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String framework,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) Integer minDownloads,
            @RequestParam(required = false) String metric,
            @RequestParam(required = false) Float minMetricValue,
            @RequestParam(required = false) String search) {

        Page<ModelV2DTO> m = modelService.getAllModelsV2(
                page, size, sortBy, direction, framework, tag, ownerId, minDownloads, metric, minMetricValue, search);
        PagedModel<EntityModel<ModelV2DTO>> paged = HateoasUtils.toPagedModel(m, dto -> toV2Model(dto, "/api/v2"));
        return ResponseEntity.ok().header("X-API-Version", "2").body(paged);
    }

    @Operation(summary = "Récupérer un modèle ML par ID (v1 / défaut)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Modèle trouvé"),
            @ApiResponse(responseCode = "304", description = "Non modifié (cache HTTP)"),
            @ApiResponse(responseCode = "404", description = "Modèle introuvable")
    })
    @GetMapping(value = {"/api/models/{id}", "/api/v1/models/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<ModelFullDTO>> getModelById(@PathVariable String id) {
        ModelFullDTO m = modelService.findModelById(id);
        return ResponseEntity.ok().header("X-API-Version", "1").body(toFullModel(m, "/api/v1"));
    }

    @Operation(summary = "Récupérer un modèle ML par ID (v2 via URI)")
    @GetMapping(value = "/api/v2/models/{id}", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<ModelV2DTO>> getModelByIdV2Uri(@PathVariable String id) {
        ModelV2DTO m = modelService.findModelV2ById(id);
        return ResponseEntity.ok().header("X-API-Version", "2").body(toV2Model(m, "/api/v2"));
    }

    @Operation(summary = "Récupérer un modèle ML par ID (v2 via en-tête X-API-Version: 2)")
    @GetMapping(value = "/api/models/{id}", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<ModelV2DTO>> getModelByIdV2Header(
            @RequestHeader("X-API-Version") String apiVersion,
            @PathVariable String id) {
        ModelV2DTO m = modelService.findModelV2ById(id);
        return ResponseEntity.ok().header("X-API-Version", "2").body(toV2Model(m, "/api/v2"));
    }

    @Operation(summary = "Lister les modèles d'un utilisateur")
    @GetMapping(value = {"/api/models/user/{id}", "/api/v1/models/user/{id}", "/api/v2/models/user/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<ModelPreviewDTO>>> getUserModels(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Page<ModelPreviewDTO> models = modelService.findByUserId(id, page, size, sortBy, direction);
        return ResponseEntity.ok().header("X-API-Version", "1")
                .body(HateoasUtils.toPagedModel(models, dto -> toPreviewModel(dto, "/api/v1")));
    }

    @Operation(summary = "Lister les modèles par tag")
    @GetMapping(value = {"/api/models/tags/{tag}", "/api/v1/models/tags/{tag}", "/api/v2/models/tags/{tag}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<ModelPreviewDTO>>> getModelsByTags(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Page<ModelPreviewDTO> models = modelService.findModelByTag(tag, page, size, sortBy, direction);
        return ResponseEntity.ok().header("X-API-Version", "1")
                .body(HateoasUtils.toPagedModel(models, dto -> toPreviewModel(dto, "/api/v1")));
    }

    @Operation(summary = "Créer un modèle ML")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Modèle créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Propriétaire introuvable")
    })
    @PostMapping(value = {"/api/models", "/api/v1/models", "/api/v2/models"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<ModelFullDTO>> createModel(@RequestBody ModelCreateDTO m) {
        ModelFullDTO created = modelService.createModel(m);
        URI location = URI.create(HateoasUtils.baseUrl() + "/api/v1/models/" + created.getId());
        return ResponseEntity.created(location).header("X-API-Version", "1").body(toFullModel(created, "/api/v1"));
    }

    @Operation(summary = "Mettre à jour un modèle ML")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Modèle mis à jour"),
            @ApiResponse(responseCode = "404", description = "Modèle introuvable")
    })
    @PutMapping(value = {"/api/models/{id}", "/api/v1/models/{id}", "/api/v2/models/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<ModelFullDTO>> updateModel(@RequestBody ModelCreateDTO m, @PathVariable String id) {
        ModelFullDTO updated = modelService.updateModelById(m, id);
        return ResponseEntity.ok().header("X-API-Version", "1").body(toFullModel(updated, "/api/v1"));
    }

    @Operation(summary = "Supprimer un modèle ML")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Modèle supprimé"),
            @ApiResponse(responseCode = "404", description = "Modèle introuvable")
    })
    @DeleteMapping(value = {"/api/models/{id}", "/api/v1/models/{id}", "/api/v2/models/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<Map<String, String>>> deleteModel(@PathVariable String id) {
        String message = modelService.deleteModel(id);
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("id", id);
        payload.put("message", message);
        EntityModel<Map<String, String>> resource = EntityModel.of(payload);
        resource.add(Link.of(HateoasUtils.baseUrl() + "/api/v1/models", "collection"));
        return ResponseEntity.ok().header("X-API-Version", "1").body(resource);
    }

    private EntityModel<ModelPreviewDTO> toPreviewModel(ModelPreviewDTO dto, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<ModelPreviewDTO> model = EntityModel.of(dto);
        model.add(Link.of(base + prefix + "/models/" + dto.getId(), "self"));
        model.add(Link.of(base + prefix + "/models", "collection"));
        if (dto.getOwner() != null && dto.getOwner().getId() != null) {
            model.add(Link.of(base + prefix + "/users/" + dto.getOwner().getId(), "owner"));
        }
        model.add(Link.of(base + prefix + "/evaluations/models/" + dto.getId(), "evaluations"));
        model.add(HateoasUtils.typedLink(base + prefix + "/models/" + dto.getId(), "update", "PUT"));
        model.add(HateoasUtils.typedLink(base + prefix + "/models/" + dto.getId(), "delete", "DELETE"));
        return model;
    }

    private EntityModel<ModelFullDTO> toFullModel(ModelFullDTO dto, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<ModelFullDTO> model = EntityModel.of(dto);
        model.add(Link.of(base + prefix + "/models/" + dto.getId(), "self"));
        model.add(Link.of(base + prefix + "/models", "collection"));
        if (dto.getOwner() != null && dto.getOwner().getId() != null) {
            model.add(Link.of(base + prefix + "/users/" + dto.getOwner().getId(), "owner"));
        }
        model.add(Link.of(base + prefix + "/evaluations/models/" + dto.getId(), "evaluations"));
        model.add(HateoasUtils.typedLink(base + prefix + "/models/" + dto.getId(), "update", "PUT"));
        model.add(HateoasUtils.typedLink(base + prefix + "/models/" + dto.getId(), "delete", "DELETE"));
        return model;
    }

    private EntityModel<ModelV2DTO> toV2Model(ModelV2DTO dto, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<ModelV2DTO> model = EntityModel.of(dto);
        model.add(Link.of(base + prefix + "/models/" + dto.getId(), "self"));
        model.add(Link.of(base + prefix + "/models", "collection"));
        if (dto.getOwner() != null && dto.getOwner().getId() != null) {
            model.add(Link.of(base + prefix + "/users/" + dto.getOwner().getId(), "owner"));
        }
        model.add(Link.of(base + prefix + "/evaluations/models/" + dto.getId(), "evaluations"));
        model.add(HateoasUtils.typedLink(base + prefix + "/models/" + dto.getId(), "update", "PUT"));
        model.add(HateoasUtils.typedLink(base + prefix + "/models/" + dto.getId(), "delete", "DELETE"));
        return model;
    }
}
