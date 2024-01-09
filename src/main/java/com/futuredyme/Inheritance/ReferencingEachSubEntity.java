package com.futuredyme.Inheritance;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;


@NamedEntityGraph(
        name = ReferencingEachSubEntity.FULL_FETCH,
        attributeNodes = {
                @NamedAttributeNode("subEntityWithDouble"),
                @NamedAttributeNode("subEntityWithString")
        }
)
@Entity
public class ReferencingEachSubEntity extends ReferencingSuperEntity {
    public static final String FULL_FETCH = "ReferencingEachSubEntity.fullFetch";
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_entity_with_double_id")
    private SubEntityWithDouble subEntityWithDouble;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_entity_with_string_id", nullable = false)
    private SubEntityWithString subEntityWithString;

    @OneToMany(mappedBy = "firstNesting", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<NestedEntity> nestedEntitiesAsFirst = new LinkedHashSet<>();

    @OneToMany(mappedBy = "firstNesting", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<NestedEntity> nestedEntitiesAsSecond = new LinkedHashSet<>();

    public Set<NestedEntity> getNestedEntitiesAsSecond() {
        return nestedEntitiesAsSecond;
    }

    public void setNestedEntitiesAsSecond(Set<NestedEntity> nestedEntitiesAsSecond) {
        this.nestedEntitiesAsSecond = nestedEntitiesAsSecond;
    }

    public Set<NestedEntity> getNestedEntitiesAsFirst() {
        return nestedEntitiesAsFirst;
    }

    public void setNestedEntitiesAsFirst(Set<NestedEntity> nestedEntitiesAsFirst) {
        this.nestedEntitiesAsFirst = nestedEntitiesAsFirst;
    }

    public ReferencingEachSubEntity() {
        super();
    }


    public ReferencingEachSubEntity(SubEntityWithString subEntityWithString, SubEntityWithDouble subEntityWithDouble) {
        this.subEntityWithDouble = subEntityWithDouble;
        this.subEntityWithString = subEntityWithString;
    }

    public SubEntityWithDouble getSubEntityWithDouble() {
        return subEntityWithDouble;
    }

    public void setSubEntityWithDouble(SubEntityWithDouble subEntityWithDouble) {
        this.subEntityWithDouble = subEntityWithDouble;
    }

    public SubEntityWithString getSubEntityWithString() {
        return subEntityWithString;
    }

    public void setSubEntityWithString(SubEntityWithString subEntityWithString) {
        this.subEntityWithString = subEntityWithString;
    }

    @Override
    public String getData() {
        return this.subEntityWithDouble.getDataAsString() + " " + this.subEntityWithString.getSomeSubclassString();
    }

    @Override
    public String toString() {
        return "ReferencingEachSubEntity{" +
                "id=" + id +
                ", double=" + subEntityWithDouble.getSomeSubclassDouble() +
                ", string=" + subEntityWithString.getSomeSubclassString() +
                '}';
    }
}
