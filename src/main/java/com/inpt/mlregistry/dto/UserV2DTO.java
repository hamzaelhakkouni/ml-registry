package com.inpt.mlregistry.dto;

import com.inpt.mlregistry.model.Location;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserV2DTO {

    private String id;
    private String apiVersion = "v2";
    private String title;
    private String fullName;
    private String email;
    private String organization;
    private LocalDate dateOfBirth;
    private LocalDateTime registerDate;
    private String phone;
    private String picture;
    private Location location;
    private long modelCount;
    private long evaluationCount;
}
