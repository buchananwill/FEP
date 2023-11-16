package com.futuredyme.Data.Generic;

import jakarta.persistence.*;

import java.util.*;

@Entity
public abstract class GenericEntityPatternType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "genericEntityPatternType", fetch = FetchType.LAZY)
    Set<GenericEntityPatternInstance> genericEntityPatternInstances = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    private GenericEntityPatternType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
    private Set<GenericEntityPatternType> childTypeSet = new HashSet<>();

    public GenericEntityPatternType() {
    }

    public GenericEntityPatternType(String name) {
        this.name = name;
    }

    public Set<GenericEntityPatternInstance> getGenericEntityPatternInstances() {
        return genericEntityPatternInstances;
    }

    public GenericEntityPatternType setGenericEntityPatternInstances(Set<GenericEntityPatternInstance> genericEntityPatternInstances) {
        this.genericEntityPatternInstances = genericEntityPatternInstances;
        return this;
    }

    public List<GenericEntityPatternType> getChildrenRecursively() {
        List<GenericEntityPatternType> recursiveCallList = childTypeSet.stream().map(GenericEntityPatternType::getChildrenRecursively).flatMap(List::stream).toList();
        List<GenericEntityPatternType> genericEntityPatternTypes = new ArrayList<>(recursiveCallList);
        genericEntityPatternTypes.addAll(this.childTypeSet);
        return genericEntityPatternTypes;
    }

    public GenericEntityPatternType getParentType() {
        return parentType;
    }

    public GenericEntityPatternType setParentType(GenericEntityPatternType parentType) {
        this.parentType = parentType;
        return this;
    }

    public Set<GenericEntityPatternType> getChildTypeSet() {
        return childTypeSet;
    }

    public GenericEntityPatternType setChildTypeSet(Set<GenericEntityPatternType> childTypeSet) {
        this.childTypeSet = childTypeSet;
        return this;
    }

    public Integer getId() {
        return id;
    }

    public GenericEntityPatternType setId(Integer conceptualAssetTypeId) {
        this.id = conceptualAssetTypeId;
        return this;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed entity type";
    }

    @Override
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GenericEntityPatternType that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "GenericEntityPatternType{" +
                "'" + name + '\'' +
                '}';
    }

}
