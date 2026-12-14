package com.inpt.mlregistry.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;


@Embeddable
@Setter
@Getter
public class Location {
    private String street ;
    private String city ;
    private String state ;
    private String country ;
    private String timezone ;
}
