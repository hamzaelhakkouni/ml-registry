package com.inpt.mlregistry.service;

import com.inpt.mlregistry.config.LocaleDateFormatter;
import com.inpt.mlregistry.dao.EvaluationDAO;
import com.inpt.mlregistry.dao.ModelDAO;
import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dto.EvaluationCreateDTO;
import com.inpt.mlregistry.dto.EvaluationV2DTO;
import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.model.Evaluation;
import com.inpt.mlregistry.model.Model;
import com.inpt.mlregistry.model.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class EvaluationService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "publishDate", "metric", "value", "datasetName"
    );

    private final EvaluationDAO dao;
    private final UserDAO userDao;
    private final ModelDAO modelDao;
    private final MessageSource messageSource;

    public EvaluationService(EvaluationDAO dao,
                             UserDAO userDao,
                             ModelDAO modelDao,
                             MessageSource messageSource) {
        this.dao = dao;
        this.userDao = userDao;
        this.modelDao = modelDao;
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

    public Evaluation convertEvaluationCreationToevaluation(EvaluationCreateDTO e) {
        if (e == null) {
            throw new IllegalArgumentException(msg("evaluation.required_data"));
        }

        if (e.getMetric() == null || e.getMetric().isBlank()
                || e.getDatasetName() == null || e.getDatasetName().isBlank()
                || e.getAuthor() == null || e.getAuthor().isBlank()
                || e.getModel() == null || e.getModel().isBlank()) {
            throw new IllegalArgumentException(msg("evaluation.required_fields"));
        }

        User author = userDao.findById(e.getAuthor())
                .orElseThrow(() -> new NoSuchElementException(msg("user.not_found", e.getAuthor())));
        Model model = modelDao.findById(e.getModel())
                .orElseThrow(() -> new NoSuchElementException(msg("model.not_found", e.getModel())));

        Evaluation evaluation = new Evaluation();
        evaluation.setMetric(e.getMetric());
        evaluation.setValue(e.getValue());
        evaluation.setDatasetName(e.getDatasetName());
        evaluation.setComment(e.getComment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);
        return evaluation;
    }

    public EvaluationV2DTO convertToV2(Evaluation evaluation) {
        EvaluationV2DTO dto = new EvaluationV2DTO();
        dto.setId(evaluation.getId());
        dto.setApiVersion("v2");
        dto.setMetric(evaluation.getMetric());
        dto.setValue(evaluation.getValue());
        dto.setDatasetName(evaluation.getDatasetName());
        dto.setComment(evaluation.getComment());
        dto.setPublishDate(evaluation.getPublishDate());

        if (evaluation.getAuthor() != null) {
            User author = evaluation.getAuthor();
            dto.setAuthor(new UserPreview(
                    author.getId(),
                    author.getTitle(),
                    author.getFirstName(),
                    author.getLastName(),
                    author.getPicture()
            ));
        }
        if (evaluation.getModel() != null) {
            dto.setModelId(evaluation.getModel().getId());
            dto.setModelName(evaluation.getModel().getName());
            dto.setModelFramework(evaluation.getModel().getFramework());
        }
        return dto;
    }

    private Specification<Evaluation> buildSpecification(String metric,
                                                         String datasetName,
                                                         Float minValue,
                                                         Float maxValue,
                                                         String modelId,
                                                         String authorId,
                                                         String search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (metric != null && !metric.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("metric")), metric.trim().toLowerCase()));
            }
            if (datasetName != null && !datasetName.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("datasetName")), datasetName.trim().toLowerCase()));
            }
            if (minValue != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("value"), minValue));
            }
            if (maxValue != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("value"), maxValue));
            }
            if (modelId != null && !modelId.isBlank()) {
                predicates.add(cb.equal(root.get("model").get("id"), modelId.trim()));
            }
            if (authorId != null && !authorId.isBlank()) {
                predicates.add(cb.equal(root.get("author").get("id"), authorId.trim()));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate byComment = cb.like(cb.lower(cb.coalesce(root.get("comment"), "")), pattern);
                Predicate byDataset = cb.like(cb.lower(cb.coalesce(root.get("datasetName"), "")), pattern);
                Predicate byMetric = cb.like(cb.lower(cb.coalesce(root.get("metric"), "")), pattern);
                predicates.add(cb.or(byComment, byDataset, byMetric));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluation(int page, int size) {
        return getAllEvaluation(page, size, "publishDate", "desc", null, null, null, null, null, null, null);
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluation(int page,
                                             int size,
                                             String sortBy,
                                             String direction,
                                             String metric,
                                             String datasetName,
                                             Float minValue,
                                             Float maxValue,
                                             String modelId,
                                             String authorId,
                                             String search) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Specification<Evaluation> spec = buildSpecification(metric, datasetName, minValue, maxValue, modelId, authorId, search);
        return dao.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Page<EvaluationV2DTO> getAllEvaluationV2(int page,
                                                    int size,
                                                    String sortBy,
                                                    String direction,
                                                    String metric,
                                                    String datasetName,
                                                    Float minValue,
                                                    Float maxValue,
                                                    String modelId,
                                                    String authorId,
                                                    String search) {
        return getAllEvaluation(page, size, sortBy, direction, metric, datasetName, minValue, maxValue, modelId, authorId, search)
                .map(this::convertToV2);
    }

    @Transactional(readOnly = true)
    public Evaluation getEvaluationById(String id) {
        return dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException(msg("evaluation.not_found", id)));
    }

    @Transactional(readOnly = true)
    public EvaluationV2DTO getEvaluationV2ById(String id) {
        return convertToV2(getEvaluationById(id));
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluationByModel(int page, int size, String id) {
        return getAllEvaluationByModel(page, size, id, "publishDate", "desc");
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluationByModel(int page, int size, String id, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return dao.findByModel_Id(id, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluationByUser(int page, int size, String id) {
        return getAllEvaluationByUser(page, size, id, "publishDate", "desc");
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluationByUser(int page, int size, String id, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return dao.findByAuthor_Id(id, pageable);
    }

    public Evaluation createEvaluation(EvaluationCreateDTO e) {
        Evaluation evaluation = convertEvaluationCreationToevaluation(e);
        return dao.save(evaluation);
    }

    public String deleteEvaluation(String id) {
        if (!dao.existsById(id)) {
            throw new NoSuchElementException(msg("evaluation.not_found", id));
        }
        dao.deleteById(id);
        return msg("evaluation.deleted", id);
    }
}
