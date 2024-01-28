package com.futuredyme.Generic.MetaData.Types;

import jakarta.persistence.*;

@Entity
@Table(name = "resource_unit_type", uniqueConstraints = {
        @UniqueConstraint(name = "uc_resourceunittype", columnNames = {"abbreviation"})
})
public class ResourceUnitType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false, length = 20)
    private String name;

    @Column(name = "abbreviation", nullable = false, length = 6)
    private String abbreviation;

    @Column(name = "continuous", nullable = false)
    private boolean continuous;

    public boolean getContinuous() {
        return continuous;
    }

    public void setContinuous(boolean continuous) {
        this.continuous = continuous;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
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