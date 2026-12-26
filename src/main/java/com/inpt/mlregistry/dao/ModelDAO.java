package com.inpt.mlregistry.dao;

import com.inpt.mlregistry.dto.ModelFullDTO;
import com.inpt.mlregistry.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


@Repository
public interface ModelDAO extends JpaRepository<Model, String>, JpaSpecificationExecutor<Model> {
    Page<Model> findByOwner_Id(String owner_id, Pageable pageable);
    Page<Model> findByTagsContaining(String tag, Pageable pageable);
    long countByOwner_Id(String ownerId);
}
