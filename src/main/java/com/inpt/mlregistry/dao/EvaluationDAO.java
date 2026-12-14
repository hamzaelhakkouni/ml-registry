package com.inpt.mlregistry.dao;

import com.inpt.mlregistry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationDAO extends JpaRepository<Evaluation, String> {

    Page<Evaluation> findByModel_Id(String id_model, Pageable pageable);

    Page<Evaluation> findByAuthor_Id(String id_author, Pageable pageable);
}