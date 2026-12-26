package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.config.HateoasUtils;
import com.inpt.mlregistry.dto.UserV2DTO;
import com.inpt.mlregistry.model.User;
import com.inpt.mlregistry.service.UserService;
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
@Tag(name = "Users", description = "Gestion des utilisateurs avec pagination, tri, filtrage, recherche, HATEOAS et versionnement (v1 & v2)")
public class UserController {

    private static final String[] PRODUCES = {
            MediaType.APPLICATION_JSON_VALUE,
            "application/hal+json",
            MediaType.APPLICATION_XML_VALUE,
            "text/csv"
    };

    private final UserService userservice;

    public UserController(UserService u) {
        this.userservice = u;
    }

    @Operation(summary = "Lister les utilisateurs (v1 / défaut)",
            description = "Supporte pagination, tri, filtrage (organization, city, country) et recherche (firstName, lastName, email). Versionnement via /api/v1/users ou en-tête X-API-Version: 1.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste paginée retournée"),
            @ApiResponse(responseCode = "304", description = "Non modifié (cache HTTP)"),
            @ApiResponse(responseCode = "400", description = "Paramètre de tri invalide")
    })
    @GetMapping(value = {"/api/users", "/api/v1/users"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<User>>> getAllUsers(
            @Parameter(description = "Numéro de page (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page (1-100)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Champ de tri : registerDate, firstName, lastName, email, organization, dateOfBirth")
            @RequestParam(defaultValue = "registerDate") String sortBy,
            @Parameter(description = "Direction : asc ou desc") @RequestParam(defaultValue = "desc") String direction,
            @Parameter(description = "Filtre par organisation") @RequestParam(required = false) String organization,
            @Parameter(description = "Filtre par ville") @RequestParam(required = false) String city,
            @Parameter(description = "Filtre par pays") @RequestParam(required = false) String country,
            @Parameter(description = "Recherche sur nom, prénom ou email") @RequestParam(required = false) String search) {

        Page<User> users = userservice.getAllUsers(page, size, sortBy, direction, organization, city, country, search);
        PagedModel<EntityModel<User>> paged = HateoasUtils.toPagedModel(users, u -> toUserV1Model(u, "/api/v1"));
        return ResponseEntity.ok().header("X-API-Version", "1").body(paged);
    }

    @Operation(summary = "Lister les utilisateurs (v2 via URI)",
            description = "Retourne un format enrichi v2 avec fullName, modelCount et evaluationCount.")
    @GetMapping(value = "/api/v2/users", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<UserV2DTO>>> getAllUsersV2Uri(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "registerDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String organization,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String search) {

        Page<UserV2DTO> users = userservice.getAllUsersV2(page, size, sortBy, direction, organization, city, country, search);
        PagedModel<EntityModel<UserV2DTO>> paged = HateoasUtils.toPagedModel(users, u -> toUserV2Model(u, "/api/v2"));
        return ResponseEntity.ok().header("X-API-Version", "2").body(paged);
    }

    @Operation(summary = "Lister les utilisateurs (v2 via en-tête X-API-Version: 2)")
    @GetMapping(value = "/api/users", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<PagedModel<EntityModel<UserV2DTO>>> getAllUsersV2Header(
            @RequestHeader("X-API-Version") String apiVersion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "registerDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String organization,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String search) {

        Page<UserV2DTO> users = userservice.getAllUsersV2(page, size, sortBy, direction, organization, city, country, search);
        PagedModel<EntityModel<UserV2DTO>> paged = HateoasUtils.toPagedModel(users, u -> toUserV2Model(u, "/api/v2"));
        return ResponseEntity.ok().header("X-API-Version", "2").body(paged);
    }

    @Operation(summary = "Récupérer un utilisateur par ID (v1 / défaut)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "304", description = "Non modifié (cache HTTP)"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    })
    @GetMapping(value = {"/api/users/{id}", "/api/v1/users/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<User>> getUsersById(@PathVariable String id) {
        User user = userservice.getUserById(id);
        return ResponseEntity.ok().header("X-API-Version", "1").body(toUserV1Model(user, "/api/v1"));
    }

    @Operation(summary = "Récupérer un utilisateur par ID (v2 via URI)")
    @GetMapping(value = "/api/v2/users/{id}", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<UserV2DTO>> getUserByIdV2Uri(@PathVariable String id) {
        UserV2DTO user = userservice.getUserV2ById(id);
        return ResponseEntity.ok().header("X-API-Version", "2").body(toUserV2Model(user, "/api/v2"));
    }

    @Operation(summary = "Récupérer un utilisateur par ID (v2 via en-tête X-API-Version: 2)")
    @GetMapping(value = "/api/users/{id}", headers = "X-API-Version=2", produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<UserV2DTO>> getUserByIdV2Header(
            @RequestHeader("X-API-Version") String apiVersion,
            @PathVariable String id) {
        UserV2DTO user = userservice.getUserV2ById(id);
        return ResponseEntity.ok().header("X-API-Version", "2").body(toUserV2Model(user, "/api/v2"));
    }

    @Operation(summary = "Créer un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Utilisateur créé"),
            @ApiResponse(responseCode = "400", description = "Champs obligatoires manquants")
    })
    @PostMapping(value = {"/api/users", "/api/v1/users", "/api/v2/users"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<User>> createUser(@RequestBody User u) {
        User created = userservice.createUser(u);
        EntityModel<User> model = toUserV1Model(created, "/api/v1");
        URI location = URI.create(HateoasUtils.baseUrl() + "/api/v1/users/" + created.getId());
        return ResponseEntity.created(location).header("X-API-Version", "1").body(model);
    }

    @Operation(summary = "Mettre à jour un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur mis à jour"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    })
    @PutMapping(value = {"/api/users/{id}", "/api/v1/users/{id}", "/api/v2/users/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<User>> updateUser(@PathVariable String id, @RequestBody User u) {
        User updated = userservice.updateUser(id, u);
        return ResponseEntity.ok().header("X-API-Version", "1").body(toUserV1Model(updated, "/api/v1"));
    }

    @Operation(summary = "Supprimer un utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Utilisateur supprimé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    })
    @DeleteMapping(value = {"/api/users/{id}", "/api/v1/users/{id}", "/api/v2/users/{id}"}, produces = {
            MediaType.APPLICATION_JSON_VALUE, "application/hal+json", MediaType.APPLICATION_XML_VALUE, "text/csv"
    })
    public ResponseEntity<EntityModel<Map<String, String>>> deleteUser(@PathVariable String id) {
        String message = userservice.deleteUser(id);
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("id", id);
        payload.put("message", message);
        EntityModel<Map<String, String>> resource = EntityModel.of(payload);
        resource.add(Link.of(HateoasUtils.baseUrl() + "/api/v1/users", "collection"));
        return ResponseEntity.ok().header("X-API-Version", "1").body(resource);
    }

    private EntityModel<User> toUserV1Model(User u, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<User> model = EntityModel.of(u);
        model.add(Link.of(base + prefix + "/users/" + u.getId(), "self"));
        model.add(Link.of(base + prefix + "/users", "collection"));
        model.add(Link.of(base + prefix + "/models/user/" + u.getId(), "models"));
        model.add(Link.of(base + prefix + "/evaluations/users/" + u.getId(), "evaluations"));
        model.add(HateoasUtils.typedLink(base + prefix + "/users/" + u.getId(), "update", "PUT"));
        model.add(HateoasUtils.typedLink(base + prefix + "/users/" + u.getId(), "delete", "DELETE"));
        return model;
    }

    private EntityModel<UserV2DTO> toUserV2Model(UserV2DTO u, String prefix) {
        String base = HateoasUtils.baseUrl();
        EntityModel<UserV2DTO> model = EntityModel.of(u);
        model.add(Link.of(base + prefix + "/users/" + u.getId(), "self"));
        model.add(Link.of(base + prefix + "/users", "collection"));
        model.add(Link.of(base + prefix + "/models/user/" + u.getId(), "models"));
        model.add(Link.of(base + prefix + "/evaluations/users/" + u.getId(), "evaluations"));
        model.add(HateoasUtils.typedLink(base + prefix + "/users/" + u.getId(), "update", "PUT"));
        model.add(HateoasUtils.typedLink(base + prefix + "/users/" + u.getId(), "delete", "DELETE"));
        return model;
    }
}
