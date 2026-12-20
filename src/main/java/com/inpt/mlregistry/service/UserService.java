
package com.inpt.mlregistry.service;

import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.model.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "registerDate")
        );

        Page<User> users = userDAO.findAll(pageable);

        return users ;
    }

    public UserPreview convertUser(User u) {
        UserPreview p = new UserPreview();
        p.setId(u.getId());
        p.setTitle(u.getTitle());
        p.setFirstName(u.getFirstName());
        p.setLastName(u.getLastName());
        p.setPicture(u.getPicture());
        return p;
    }

    @Transactional(readOnly = true)
    public User getUserById(String id) {
        return userDAO.findById(id).orElse(null);
    }

    public User createUser(User user) throws Exception {

        if (user == null
                || user.getFirstName() == null || user.getFirstName().isBlank()
                || user.getLastName() == null || user.getLastName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()) {

            throw new Exception("Les champs obligatoires sont manquants");
        }

        return userDAO.save(user);
    }

    public User updateUser(String id, User u) {

        User existingUser = getUserById(id);
        if (existingUser == null || u == null) {
            return null;
        }

        if (u.getFirstName() != null) {
            existingUser.setFirstName(u.getFirstName());
        }
        if (u.getLastName() != null) {
            existingUser.setLastName(u.getLastName());
        }
        if (u.getEmail() != null) {
            existingUser.setEmail(u.getEmail());
        }
        if (u.getDateOfBirth() != null) {
            existingUser.setDateOfBirth(u.getDateOfBirth());
        }
        if (u.getLocation() != null) {
            existingUser.setLocation(u.getLocation());
        }
        if (u.getPhone() != null) {
            existingUser.setPhone(u.getPhone());
        }
        if (u.getPicture() != null) {
            existingUser.setPicture(u.getPicture());
        }
        if (u.getOrganization() != null) {
            existingUser.setOrganization(u.getOrganization());
        }
        if (u.getTitle() != null) {
            existingUser.setTitle(u.getTitle());
        }

        return userDAO.save(existingUser);
    }

    public String deleteUser(String id) {

        User user = getUserById(id);
        if (user != null) {
            userDAO.deleteById(user.getId());
        }

        return id;
    }
}
