package com.futuredyme.Data.Generic.MetaData.Relationships;


import jakarta.persistence.*;

import java.util.ArrayList;


@Entity
@Table(name = "graph_type")
public class GraphType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 36)
    private String name;

    public GraphType() {
    }

    public GraphType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}