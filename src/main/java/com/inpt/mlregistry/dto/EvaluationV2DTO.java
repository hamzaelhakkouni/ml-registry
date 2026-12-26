package com.inpt.mlregistry.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationV2DTO {

    private String id;
    private String apiVersion = "v2";
    private String metric;
    private float value;
    private String datasetName;
    private String comment;
    private LocalDateTime publishDate;
    private UserPreview author;
    private String modelId;
    private String modelName;
    private String modelFramework;
}
