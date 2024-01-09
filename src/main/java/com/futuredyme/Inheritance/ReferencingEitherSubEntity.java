package com.futuredyme.Inheritance;

import jakarta.persistence.*;


@Entity
public class ReferencingEitherSubEntity extends ReferencingSuperEntity {

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "super_entity_id", nullable = false)
    private SuperEntity superEntity;

    public ReferencingEitherSubEntity() {
        super();
    }

    public ReferencingEitherSubEntity(SuperEntity superEntity) {
        super();
        this.superEntity = superEntity;
    }

    @Override
    public String getData() {
        return superEntity.getDataAsString();
    }

    public SuperEntity getSuperEntity() {
        return superEntity;
    }

    public void setSuperEntity(SuperEntity superEntity) {
        this.superEntity = superEntity;
    }

    @Override
    public String toString() {
        return "ReferencingEitherSubEntity{" +
                "id=" + super.getId() +
                ", data=" + superEntity.getDataAsString() +
                '}';
    }
}
