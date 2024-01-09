package com.futuredyme.Inheritance;

import jakarta.persistence.*;


@Entity

public class ReferencingEntityDouble extends ReferencingSuperEntity{

    @Override
    public String getData() {
        return subEntityWithDouble.getDataAsString();
    }

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "sub_entity_with_double_id", nullable = false)
    private SubEntityWithDouble subEntityWithDouble;

    public ReferencingEntityDouble() {
        super();
    }


    public ReferencingEntityDouble(SubEntityWithDouble subEntityWithDouble) {
        this.subEntityWithDouble = subEntityWithDouble;
    }

    public SubEntityWithDouble getSubEntityWithDouble() {
        return subEntityWithDouble;
    }

    public void setSubEntityWithDouble(SubEntityWithDouble subEntityWithDouble) {
        this.subEntityWithDouble = subEntityWithDouble;
    }

    @Override
    public String toString() {
        return "ReferencingEntityWithDouble{" +
                "id=" + id +
                ", double=" + subEntityWithDouble.getSomeSubclassDouble() +
                '}';
    }
}
