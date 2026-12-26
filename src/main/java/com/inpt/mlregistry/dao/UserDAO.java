package com.inpt.mlregistry.dao;

import com.inpt.mlregistry.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserDAO extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {

}
