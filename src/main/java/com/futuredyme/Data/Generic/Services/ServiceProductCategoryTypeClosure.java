package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;

import java.util.Objects;

@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"descendant", "depth"})}, name = "service_product_category_type_closure")
@Entity
public class ServiceProductCategoryTypeClosure {

    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne
    @JoinColumn(name = "ancestor")
    private ServiceProductCategoryType ancestor;
    @ManyToOne
    @JoinColumn(name = "descendant")
    private ServiceProductCategoryType descendant;
    private int depth;

    public ServiceProductCategoryTypeClosure(ServiceProductCategoryType ancestor, ServiceProductCategoryType descendant, int depth) {
        this.ancestor = ancestor;
        this.descendant = descendant;
        this.depth = depth;
    }

    public ServiceProductCategoryTypeClosure() {
    }


    public Long getId() {
        return id;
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
        if (id != null) return Objects.hash(id);
        else return Objects.hash(ancestor, descendant, depth);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCategoryTypeClosure that)) return false;
        if (id != null && that.id != null) return id.equals(that.id);
        return depth == that.depth && Objects.equals(ancestor, that.ancestor) && Objects.equals(descendant, that.descendant);
    }
}
