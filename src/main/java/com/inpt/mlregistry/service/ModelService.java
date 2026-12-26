package com.inpt.mlregistry.service;

import com.inpt.mlregistry.config.LocaleDateFormatter;
import com.inpt.mlregistry.dao.EvaluationDAO;
import com.inpt.mlregistry.dao.ModelDAO;
import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dto.ModelCreateDTO;
import com.inpt.mlregistry.dto.ModelFullDTO;
import com.inpt.mlregistry.dto.ModelPreviewDTO;
import com.inpt.mlregistry.dto.ModelV2DTO;
import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.model.Evaluation;
import com.inpt.mlregistry.model.Model;
import com.inpt.mlregistry.model.User;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ModelService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "publishDate", "name", "framework", "version", "downloads"
    );

    private final ModelDAO modelDao;
    private final UserDAO userDao;
    private final EvaluationDAO evaluationDao;
    private final MessageSource messageSource;

    public ModelService(ModelDAO modelDao,
                        UserDAO userDao,
                        EvaluationDAO evaluationDao,
                        MessageSource messageSource) {
        this.modelDao = modelDao;
        this.userDao = userDao;
        this.evaluationDao = evaluationDao;
        this.messageSource = messageSource;
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, key, LocaleDateFormatter.currentLocale());
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        String safeSort = (sortBy == null || sortBy.isBlank()) ? "publishDate" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(safeSort)) {
            throw new IllegalArgumentException(msg("error.invalid_sort", safeSort));
        }
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        return PageRequest.of(safePage, safeSize, Sort.by(dir, safeSort));
    }

    private UserPreview convertUser(User user) {
        UserPreview preview = new UserPreview();
        preview.setId(user.getId());
        preview.setTitle(user.getTitle());
        preview.setFirstName(user.getFirstName());
        preview.setLastName(user.getLastName());
        preview.setPicture(user.getPicture());
        return preview;
    }

    private ModelPreviewDTO convertToPreview(Model model) {
        ModelPreviewDTO dto = new ModelPreviewDTO();
        dto.setId(model.getId());
        dto.setName(model.getName());

        String description = model.getDescription();
        if (description != null && description.length() > 50) {
            description = description.substring(0, 50);
        }

        dto.setDescription(description);
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(convertUser(model.getOwner()));
        return dto;
    }

    private ModelFullDTO convertToFull(Model model) {
        ModelFullDTO dto = new ModelFullDTO();
        dto.setId(model.getId());
        dto.setName(model.getName());
        dto.setDescription(model.getDescription());
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setArtifactUrl(model.getArtifactUrl());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(convertUser(model.getOwner()));
        return dto;
    }

    private ModelV2DTO convertToV2(Model model) {
        ModelV2DTO dto = new ModelV2DTO();
        dto.setId(model.getId());
        dto.setApiVersion("v2");
        dto.setName(model.getName());
        dto.setDescription(model.getDescription());
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setArtifactUrl(model.getArtifactUrl());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(convertUser(model.getOwner()));

        List<Evaluation> evaluations = evaluationDao.findByModel_Id(model.getId());
        dto.setEvaluationCount(evaluations.size());

        Map<String, Float> bestMetrics = new LinkedHashMap<>();
        for (Evaluation eval : evaluations) {
            String metric = eval.getMetric();
            if (metric == null) {
                continue;
            }
            boolean lowerIsBetter = "rmse".equalsIgnoreCase(metric) || "mae".equalsIgnoreCase(metric);
            bestMetrics.merge(metric, eval.getValue(), (existing, candidate) ->
                    lowerIsBetter ? Math.min(existing, candidate) : Math.max(existing, candidate));
        }
        dto.setBestMetrics(bestMetrics);
        return dto;
    }

    private Specification<Model> buildSpecification(String framework,
                                                    String tag,
                                                    String ownerId,
                                                    Integer minDownloads,
                                                    String metric,
                                                    Float minMetricValue,
                                                    String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (framework != null && !framework.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("framework")), framework.trim().toLowerCase()));
            }
            if (tag != null && !tag.isBlank()) {
                predicates.add(cb.isMember(tag.trim(), root.get("tags")));
            }
            if (ownerId != null && !ownerId.isBlank()) {
                predicates.add(cb.equal(root.get("owner").get("id"), ownerId.trim()));
            }
            if (minDownloads != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("downloads"), minDownloads));
            }
            if ((metric != null && !metric.isBlank()) || minMetricValue != null) {
                Subquery<String> sub = query.subquery(String.class);
                Root<Evaluation> evalRoot = sub.from(Evaluation.class);
                List<Predicate> subPreds = new ArrayList<>();
                subPreds.add(cb.equal(evalRoot.get("model"), root));
                if (metric != null && !metric.isBlank()) {
                    subPreds.add(cb.equal(cb.lower(evalRoot.get("metric")), metric.trim().toLowerCase()));
                }
                if (minMetricValue != null) {
                    subPreds.add(cb.greaterThanOrEqualTo(evalRoot.get("value"), minMetricValue));
                }
                sub.select(evalRoot.get("id")).where(subPreds.toArray(new Predicate[0]));
                predicates.add(cb.exists(sub));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate byName = cb.like(cb.lower(cb.coalesce(root.get("name"), "")), pattern);
                Predicate byDesc = cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern);
                predicates.add(cb.or(byName, byDesc));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> getAllModels(int page, int size) {
        return getAllModels(page, size, "publishDate", "desc", null, null, null, null, null, null, null);
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> getAllModels(int page,
                                              int size,
                                              String sortBy,
                                              String direction,
                                              String framework,
                                              String tag,
                                              String ownerId,
                                              Integer minDownloads,
                                              String metric,
                                              Float minMetricValue,
                                              String search) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Specification<Model> spec = buildSpecification(framework, tag, ownerId, minDownloads, metric, minMetricValue, search);
        return modelDao.findAll(spec, pageable).map(this::convertToPreview);
    }

    @Transactional(readOnly = true)
    public Page<ModelV2DTO> getAllModelsV2(int page,
                                           int size,
                                           String sortBy,
                                           String direction,
                                           String framework,
                                           String tag,
                                           String ownerId,
                                           Integer minDownloads,
                                           String metric,
                                           Float minMetricValue,
                                           String search) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Specification<Model> spec = buildSpecification(framework, tag, ownerId, minDownloads, metric, minMetricValue, search);
        return modelDao.findAll(spec, pageable).map(this::convertToV2);
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> findByUserId(String id, int page, int size) {
        return findByUserId(id, page, size, "publishDate", "desc");
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> findByUserId(String id, int page, int size, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return modelDao.findByOwner_Id(id, pageable).map(this::convertToPreview);
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> findModelByTag(String tag, int page, int size) {
        return findModelByTag(tag, page, size, "publishDate", "desc");
    }

    @Transactional(readOnly = true)
    public Page<ModelPreviewDTO> findModelByTag(String tag, int page, int size, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return modelDao.findByTagsContaining(tag, pageable).map(this::convertToPreview);
    }

    @Transactional(readOnly = true)
    public ModelFullDTO findModelById(String id) {
        Model model = modelDao.findById(id)
                .orElseThrow(() -> new NoSuchElementException(msg("model.not_found", id)));
        return convertToFull(model);
    }

    @Transactional(readOnly = true)
    public ModelV2DTO findModelV2ById(String id) {
        Model model = modelDao.findById(id)
                .orElseThrow(() -> new NoSuchElementException(msg("model.not_found", id)));
        return convertToV2(model);
    }

    public ModelFullDTO createModel(ModelCreateDTO m) {
        if (m == null) {
            throw new IllegalArgumentException(msg("model.required_data"));
        }

        if (m.getOwnerId() == null || m.getOwnerId().isBlank()
                || m.getName() == null || m.getName().isBlank()
                || m.getFramework() == null || m.getFramework().isBlank()
                || m.getVersion() == null || m.getVersion().isBlank()) {
            throw new IllegalArgumentException(msg("model.required_fields"));
        }

        User owner = userDao.findById(m.getOwnerId())
                .orElseThrow(() -> new NoSuchElementException(msg("user.not_found", m.getOwnerId())));

        Model model = new Model();
        model.setName(m.getName());
        model.setDescription(m.getDescription());
        model.setFramework(m.getFramework());
        model.setVersion(m.getVersion());
        model.setTags(m.getTags() != null ? m.getTags() : new ArrayList<>());
        model.setOwner(owner);
        model.setArtifactUrl(m.getArtifactUrl());

        return convertToFull(modelDao.save(model));
    }

    public ModelFullDTO updateModelById(ModelCreateDTO m, String id) {
        if (m == null) {
            throw new IllegalArgumentException(msg("model.required_data"));
        }

        Model model = modelDao.findById(id)
                .orElseThrow(() -> new NoSuchElementException(msg("model.not_found", id)));

        if (m.getName() != null) {
            model.setName(m.getName());
        }
        if (m.getDescription() != null) {
            model.setDescription(m.getDescription());
        }
        if (m.getFramework() != null) {
            model.setFramework(m.getFramework());
        }
        if (m.getVersion() != null) {
            model.setVersion(m.getVersion());
        }
        if (m.getTags() != null) {
            model.setTags(m.getTags());
        }
        if (m.getArtifactUrl() != null) {
            model.setArtifactUrl(m.getArtifactUrl());
        }

        return convertToFull(modelDao.save(model));
    }

    public String deleteModel(String id) {
        if (!modelDao.existsById(id)) {
            throw new NoSuchElementException(msg("model.not_found", id));
        }
        modelDao.deleteById(id);
        return msg("model.deleted", id);
    }
}
