
package com.inpt.mlregistry.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String metric;

    @Column(name = "evaluation_value")
    private float value;

    private String datasetName;

    private String comment;

    @ManyToOne
    @JoinColumn(name = "author_id", referencedColumnName = "id")
    private User author;

    @ManyToOne
    @JoinColumn(name = "model_id", referencedColumnName = "id")
    private Model model;

    private LocalDateTime publishDate;

    @PrePersist
    public void prePersist() {
        if (publishDate == null) {
            publishDate = LocalDateTime.now();
        }
    }
}
