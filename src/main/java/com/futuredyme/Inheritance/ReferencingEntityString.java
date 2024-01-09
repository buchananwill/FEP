package com.futuredyme.Inheritance;

import jakarta.persistence.*;

@Entity

public class ReferencingEntityString extends ReferencingSuperEntity{


    @Override
    public String getData() {
        return subEntityWithString.getDataAsString();
    }

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "sub_entity_with_string_id", nullable = false)
    private SubEntityWithString subEntityWithString;

    public ReferencingEntityString() {
    }

    public ReferencingEntityString(SubEntityWithString s) {
        this.subEntityWithString = s;
    }

    public SubEntityWithString getSubEntityWithString() {
        return subEntityWithString;
    }

    public void setSubEntityWithString(SubEntityWithString subEntityWithString) {
        this.subEntityWithString = subEntityWithString;
    }

    @Override
    public String toString() {
        return "ReferencingEntityString{" +
                "id=" + id +
                ", String=" + subEntityWithString.getSomeSubclassString() +
                '}';
    }
}
