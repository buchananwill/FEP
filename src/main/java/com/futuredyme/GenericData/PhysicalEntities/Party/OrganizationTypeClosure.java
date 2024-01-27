package com.futuredyme.GenericData.PhysicalEntities.Party;

import jakarta.persistence.*;

@Entity
public class OrganizationTypeClosure {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;



    public Long getId() {
        return id;
    }
}
