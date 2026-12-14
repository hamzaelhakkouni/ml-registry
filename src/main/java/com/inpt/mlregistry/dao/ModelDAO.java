package com.inpt.mlregistry.dao;

import com.inpt.mlregistry.dto.ModelFullDTO;
import com.inpt.mlregistry.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;


@Repository
public interface ModelDAO extends JpaRepository<Model , String> {
    public Page<Model> findByOwner_Id(String owner_id , Pageable pageable);
    public Page<Model> findByTagsContaining(String tag , Pageable pageable);
}
