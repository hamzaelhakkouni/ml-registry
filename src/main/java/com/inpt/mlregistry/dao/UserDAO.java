package com.inpt.mlregistry.dao;

import com.inpt.mlregistry.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.yaml.snakeyaml.events.Event;

@Repository
public interface UserDAO extends JpaRepository<User , String> {

}
