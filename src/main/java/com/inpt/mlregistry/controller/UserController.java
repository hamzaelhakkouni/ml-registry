package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.model.User;
import com.inpt.mlregistry.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/users")

public class UserController {
    private final UserService userservice ;
    public UserController(UserService u){
        this.userservice = u ;
    }
    @GetMapping
    public ResponseEntity<Page<User>> getAllUsers(){
        return ResponseEntity.ok(userservice.getAllUsers(0 , 10));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUsersById(@PathVariable String id){
        return ResponseEntity.ok(userservice.getUserById(id));
    }
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User u) throws Exception {
        return ResponseEntity.status(201).body(userservice.createUser(u));
    }
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id , @RequestBody User u){
        return ResponseEntity.ok(userservice.updateUser(id , u));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id){
        return ResponseEntity.ok(userservice.deleteUser(id));
    }
}

