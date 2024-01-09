package com.futuredyme.Inheritance;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class ReferencingSuperEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    protected Long id;

    public abstract String getData();

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
