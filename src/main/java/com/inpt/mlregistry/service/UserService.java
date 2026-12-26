package com.inpt.mlregistry.service;

import com.inpt.mlregistry.config.LocaleDateFormatter;
import com.inpt.mlregistry.dao.EvaluationDAO;
import com.inpt.mlregistry.dao.ModelDAO;
import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dto.UserPreview;
import com.inpt.mlregistry.dto.UserV2DTO;
import com.inpt.mlregistry.model.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class UserService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "registerDate", "firstName", "lastName", "email", "organization", "dateOfBirth"
    );

    private final UserDAO userDAO;
    private final ModelDAO modelDAO;
    private final EvaluationDAO evaluationDAO;
    private final MessageSource messageSource;

    public UserService(UserDAO userDAO,
                       ModelDAO modelDAO,
                       EvaluationDAO evaluationDAO,
                       MessageSource messageSource) {
        this.userDAO = userDAO;
        this.modelDAO = modelDAO;
        this.evaluationDAO = evaluationDAO;
        this.messageSource = messageSource;
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        String safeSort = (sortBy == null || sortBy.isBlank()) ? "registerDate" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(safeSort)) {
            throw new IllegalArgumentException(msg("error.invalid_sort", safeSort));
        }
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        return PageRequest.of(safePage, safeSize, Sort.by(dir, safeSort));
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, key, LocaleDateFormatter.currentLocale());
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(int page, int size) {
        return getAllUsers(page, size, "registerDate", "desc", null, null, null, null);
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(int page,
                                  int size,
                                  String sortBy,
                                  String direction,
                                  String organization,
                                  String city,
                                  String country,
                                  String search) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);

        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (organization != null && !organization.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("organization")), organization.trim().toLowerCase()));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("location").get("city")), city.trim().toLowerCase()));
            }
            if (country != null && !country.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("location").get("country")), country.trim().toLowerCase()));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate byFirst = cb.like(cb.lower(cb.coalesce(root.get("firstName"), "")), pattern);
                Predicate byLast = cb.like(cb.lower(cb.coalesce(root.get("lastName"), "")), pattern);
                Predicate byEmail = cb.like(cb.lower(cb.coalesce(root.get("email"), "")), pattern);
                predicates.add(cb.or(byFirst, byLast, byEmail));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return userDAO.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Page<UserV2DTO> getAllUsersV2(int page,
                                         int size,
                                         String sortBy,
                                         String direction,
                                         String organization,
                                         String city,
                                         String country,
                                         String search) {
        return getAllUsers(page, size, sortBy, direction, organization, city, country, search)
                .map(this::convertToV2);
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
    public UserV2DTO convertToV2(User u) {
        UserV2DTO dto = new UserV2DTO();
        dto.setId(u.getId());
        dto.setApiVersion("v2");
        dto.setTitle(u.getTitle());
        String fullName = ((u.getFirstName() != null ? u.getFirstName() : "") + " "
                + (u.getLastName() != null ? u.getLastName() : "")).trim();
        dto.setFullName(fullName);
        dto.setEmail(u.getEmail());
        dto.setOrganization(u.getOrganization());
        dto.setDateOfBirth(u.getDateOfBirth());
        dto.setRegisterDate(u.getRegisterDate());
        dto.setPhone(u.getPhone());
        dto.setPicture(u.getPicture());
        dto.setLocation(u.getLocation());
        dto.setModelCount(modelDAO.countByOwner_Id(u.getId()));
        dto.setEvaluationCount(evaluationDAO.countByAuthor_Id(u.getId()));
        return dto;
    }

    @Transactional(readOnly = true)
    public User getUserById(String id) {
        return userDAO.findById(id)
                .orElseThrow(() -> new NoSuchElementException(msg("user.not_found", id)));
    }

    @Transactional(readOnly = true)
    public UserV2DTO getUserV2ById(String id) {
        return convertToV2(getUserById(id));
    }

    public User createUser(User user) {
        if (user == null
                || user.getFirstName() == null || user.getFirstName().isBlank()
                || user.getLastName() == null || user.getLastName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException(msg("user.required_fields"));
        }
        return userDAO.save(user);
    }

    public User updateUser(String id, User u) {
        User existingUser = getUserById(id);
        if (u == null) {
            throw new IllegalArgumentException(msg("user.required_fields"));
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
        userDAO.deleteById(user.getId());
        return msg("user.deleted", id);
    }
}
