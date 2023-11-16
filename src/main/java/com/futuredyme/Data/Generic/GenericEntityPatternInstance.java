package com.futuredyme.Data.Generic;


import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public abstract class GenericEntityPatternInstance {
    @Id
    @GeneratedValue
    @Column(name = "generic_entity_pattern_id")
    private Integer id;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private GenericEntityPatternType genericEntityPatternType;

    @ManyToOne(fetch = FetchType.LAZY)
    private GenericEntityPatternInstance parentEntity;
    @OneToMany(mappedBy = "parentEntity", fetch = FetchType.LAZY)
    private List<GenericEntityPatternInstance> childEntities = new ArrayList<>();

    public GenericEntityPatternInstance(String name) {
        this.name = name;

    }

    public GenericEntityPatternInstance(@NotNull String name, @NotNull GenericEntityPatternType genericEntityPatternType, @NotNull GenericEntityPatternInstance parentEntity) {
        setName(name);
        this.genericEntityPatternType = genericEntityPatternType;
    }

    public GenericEntityPatternInstance() {
    }

    public GenericEntityPatternInstance getParentEntity() {
        return parentEntity;
    }

    public void setParentEntity(GenericEntityPatternInstance parentEntity) {
        boolean recursiveChildMatch = parentEntity.getChildrenRecursively().stream().anyMatch(genericEntityPatternInstance -> genericEntityPatternInstance.equals(this));
        if (!recursiveChildMatch) {
            this.parentEntity = parentEntity;
            parentEntity.getChildEntities().add(this);
        }
        else throw new CircularHierarchyException("Could not add entity as parent: circular hierarchy would be created: " + this);
    }

    public List<GenericEntityPatternInstance> getChildrenRecursively() {
        List<GenericEntityPatternInstance> list = childEntities.stream().map(GenericEntityPatternInstance::getChildrenRecursively).flatMap(List::stream).toList();
        ArrayList<GenericEntityPatternInstance> genericEntityPatternInstances = new ArrayList<>(list);
        genericEntityPatternInstances.addAll(this.childEntities);
        return genericEntityPatternInstances;
    }

    public List<GenericEntityPatternInstance> getChildEntities() {
        return childEntities;
    }

    private void setChildEntities(List<GenericEntityPatternInstance> childEntities) {
        this.childEntities = childEntities;
    }

    public GenericEntityPatternType getGenericEntityPatternType() {
        return genericEntityPatternType;
    }

    public GenericEntityPatternInstance setGenericEntityPatternType(GenericEntityPatternType genericEntityPatternType) {
        this.genericEntityPatternType = genericEntityPatternType;
        return this;
    }

    public Integer getId() {
        return id;
    }

    public GenericEntityPatternInstance setId(Integer subjectId) {
        this.id = subjectId;
        return this;
    }

    public String getName() {
        return name;
    }

    public GenericEntityPatternInstance setName(String subjectName) {
        this.name = subjectName;
        return this;
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (GenericEntityPatternInstance) obj;
        if (id != null && that.getId() != null)
            return id.equals(that.getId());
        else return Objects.equals(this.name, that.getName());
    }

    @Override
    public String toString() {
        return "GenericEntityPatternInstance{" +
                genericEntityPatternType +
                ": '" + name + "'" +
                '}';
    }

}
