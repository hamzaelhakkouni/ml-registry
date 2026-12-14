
package com.inpt.mlregistry.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String title ;
    private String firstName;
    private String lastName;
    private String email;
    private String organization ;
    private LocalDate dateOfBirth;
    private LocalDateTime registerDate ;
    private String phone ;
    private String picture ;
    @Embedded
    private Location location ;
    @PrePersist
    public void prePersist() {
        registerDate = LocalDateTime.now();
    }

}
