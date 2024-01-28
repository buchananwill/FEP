package com.futuredyme.Generic.MetaData.Relationships;

import jakarta.persistence.*;

@Entity
@Table(name = "resource_location")
public class ResourceLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}