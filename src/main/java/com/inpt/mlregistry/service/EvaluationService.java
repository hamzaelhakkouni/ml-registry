
package com.inpt.mlregistry.service;

import com.inpt.mlregistry.dao.EvaluationDAO;
import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dao.ModelDAO;
import com.inpt.mlregistry.dto.EvaluationCreateDTO;
import com.inpt.mlregistry.model.Evaluation;
import com.inpt.mlregistry.model.User;
import com.inpt.mlregistry.model.Model;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EvaluationService {

    private EvaluationDAO dao;
    private UserDAO userDao;
    private ModelDAO modelDao;

    public EvaluationService(EvaluationDAO dao, UserDAO userDao, ModelDAO modelDao) {
        this.dao = dao;
        this.userDao = userDao;
        this.modelDao = modelDao;
    }

    public Evaluation convertEvaluationCreationToevaluation(EvaluationCreateDTO e) {
        Evaluation evaluation = new Evaluation();

        if (e == null) {
            throw new IllegalArgumentException("Les données de l'évaluation sont obligatoires");
        }

        if (e.getMetric() == null || e.getMetric().isBlank()
                || e.getDatasetName() == null || e.getDatasetName().isBlank()
                || e.getAuthor() == null || e.getAuthor().isBlank()
                || e.getModel() == null || e.getModel().isBlank()) {
            throw new IllegalArgumentException("Les champs obligatoires sont manquants");
        }

        User author = userDao.findById(e.getAuthor())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        Model model = modelDao.findById(e.getModel())
                .orElseThrow(() -> new IllegalArgumentException("Modèle introuvable"));

        evaluation.setMetric(e.getMetric());
        evaluation.setValue(e.getValue());
        evaluation.setDatasetName(e.getDatasetName());
        evaluation.setComment(e.getComment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);

        return evaluation;
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluation(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "publishDate")
        );

        return dao.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluationByModel(int page, int size, String id) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "publishDate")
        );

        return dao.findByModel_Id(id, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Evaluation> getAllEvaluationByUser(int page, int size, String id) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "publishDate")
        );

        return dao.findByAuthor_Id(id, pageable);
    }

    public Evaluation createEvaluation(EvaluationCreateDTO e) {
        Evaluation evaluation = convertEvaluationCreationToevaluation(e);
        return dao.save(evaluation);
    }

    public String deleteEvaluation(String id) {
        dao.deleteById(id);
        return id;
    }
}
