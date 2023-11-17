package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;

import java.util.Objects;

@Table(name = "service_category_type_closure", uniqueConstraints = {@UniqueConstraint(columnNames = {"ancestor", "descendant"})})
@Entity
public class ServiceCategoryTypeClosure {

    @Id
    @ManyToOne
    @JoinColumn(name = "ancestor")
    private ServiceCategoryType ancestor;
    @Id
    @ManyToOne
    @JoinColumn(name = "descendant")
    private ServiceCategoryType descendant;
    @Id
    private int depth;

    public ServiceCategoryTypeClosure(ServiceCategoryType ancestor, ServiceCategoryType descendant, int depth) {
        this.ancestor = ancestor;
        this.descendant = descendant;
        this.depth = depth;
    }

    public ServiceCategoryTypeClosure() {
    }


    public ServiceCategoryType getAncestor() {
        return ancestor;
    }

    public ServiceCategoryType getDescendant() {
        return descendant;
    }

    public int getDepth() {
        return depth;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ancestor, descendant, depth);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceCategoryTypeClosure that)) return false;
        return depth == that.getDepth() && Objects.equals(ancestor, that.getAncestor()) && Objects.equals(descendant, that.getDescendant());
    }
}
