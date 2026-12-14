
package com.inpt.mlregistry.dto;

import com.inpt.mlregistry.dto.UserPreview;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModelPreviewDTO {

    private String id;
    private String name;
    private String description;
    private String framework;
    private String version;
    private Integer downloads;
    private List<String> tags;
    private LocalDateTime publishDate;
    private UserPreview owner;
}
