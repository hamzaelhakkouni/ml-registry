
package com.inpt.mlregistry.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "models")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String description;
    private String framework;
    private String version;
    private String artifactUrl;

    private Integer downloads = 0;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "model_tags",
            joinColumns = @JoinColumn(name = "model_id")
    )
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();


    private LocalDateTime publishDate;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @PrePersist
    public void prePersist() {
        if(publishDate == null){
            publishDate = LocalDateTime.now();
        }

        if (downloads == null) {
            downloads = 0;
        }
    }
}
