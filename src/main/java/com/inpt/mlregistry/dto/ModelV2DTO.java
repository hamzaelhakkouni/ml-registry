package com.inpt.mlregistry.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModelV2DTO {

    private String id;
    private String apiVersion = "v2";
    private String name;
    private String description;
    private String framework;
    private String version;
    private String artifactUrl;
    private Integer downloads;
    private List<String> tags;
    private LocalDateTime publishDate;
    private UserPreview owner;
    private long evaluationCount;
    private Map<String, Float> bestMetrics;
}
