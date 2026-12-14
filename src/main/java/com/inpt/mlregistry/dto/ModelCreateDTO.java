package com.inpt.mlregistry.dto;

import com.inpt.mlregistry.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ModelCreateDTO {
    private String name;
    private String description;
    private String framework;
    private String version;
    private String artifactUrl;
    private List<String> tags;
    private String ownerId;
}
