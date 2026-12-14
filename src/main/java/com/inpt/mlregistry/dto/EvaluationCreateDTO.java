package com.inpt.mlregistry.dto;

import com.inpt.mlregistry.model.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationCreateDTO {
    private String metric ;
    private float value ;
    private String datasetName ;
    private String comment ;
    private String author ;
    private String model ;
}
