package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.model.User;
import com.inpt.mlregistry.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/users")

public class UserController {
    private final UserService userservice ;
    public UserController(UserService u){
        this.userservice = u ;
    }
    @GetMapping
    public ResponseEntity<List<UserPreview>> getAllUsers(){
        Page<User> liste =  userservice.getAllUsers(0 , 10);
        List<UserPreview> users = new ArrayList<>();
        for( User u : liste){
            users.add(userservice.convertUser(u));
        }
        return ResponseEntity.ok(users);

    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUsersById(@PathVariable String id){
        return ResponseEntity.ok(userservice.getUserById(id));
    }
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User u) throws Exception {
        return ResponseEntity.status(201).body(userservice.createUser(u));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id , @RequestBody User u){
        return ResponseEntity.ok(userservice.updateUser(id , u));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id){
        return ResponseEntity.ok(userservice.deleteUser(id));
    }

}

