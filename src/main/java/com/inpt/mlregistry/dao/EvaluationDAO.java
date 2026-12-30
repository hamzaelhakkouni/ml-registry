package com.inpt.mlregistry.dao;

import com.inpt.mlregistry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationDAO extends JpaRepository<Evaluation, String>, JpaSpecificationExecutor<Evaluation> {

    Page<Evaluation> findByModel_Id(String id_model, Pageable pageable);

    Page<Evaluation> findByAuthor_Id(String id_author, Pageable pageable);

    List<Evaluation> findByModel_Id(String modelId);

    long countByModel_Id(String modelId);

    long countByAuthor_Id(String authorId);
}
