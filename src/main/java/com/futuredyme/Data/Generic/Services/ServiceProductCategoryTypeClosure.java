package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;

import java.util.Objects;

@Table(name = "service_product_category_type_closure", uniqueConstraints = {@UniqueConstraint(columnNames = {"ancestor", "descendant"})})
@Entity
public class ServiceProductCategoryTypeClosure {

    @Id
    @ManyToOne
    @JoinColumn(name = "ancestor")
    private ServiceProductCategoryType ancestor;
    @Id
    @ManyToOne
    @JoinColumn(name = "descendant")
    private ServiceProductCategoryType descendant;
    @Id
    private int depth;

    public ServiceProductCategoryTypeClosure(ServiceProductCategoryType ancestor, ServiceProductCategoryType descendant, int depth) {
        this.ancestor = ancestor;
        this.descendant = descendant;
        this.depth = depth;
    }

    public ServiceProductCategoryTypeClosure() {
    }


    public ServiceProductCategoryType getAncestor() {
        return ancestor;
    }

    public ServiceProductCategoryType getDescendant() {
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
        if (!(o instanceof ServiceProductCategoryTypeClosure that)) return false;
        return depth == that.getDepth() && Objects.equals(ancestor, that.getAncestor()) && Objects.equals(descendant, that.getDescendant());
    }
}
