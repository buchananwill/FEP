package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;

import java.util.Objects;

    @Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"descendant", "ancestor"})}, name = "service_product_type_closure")
    @Entity
public class ServiceProductTypeClosure {
        @Id
        @ManyToOne
        @JoinColumn(name = "ancestor")
        private ServiceProductType ancestor;
        @Id
        @ManyToOne
        @JoinColumn(name = "descendant")
        private ServiceProductType descendant;
        @Id
        private int depth;

        public ServiceProductTypeClosure(ServiceProductType ancestor, ServiceProductType descendant, int depth) {
            this.ancestor = ancestor;
            this.descendant = descendant;
            this.depth = depth;
        }

        public ServiceProductTypeClosure() {
        }




        public ServiceProductType getAncestor() {
            return ancestor;
        }

        public ServiceProductType getDescendant() {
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
            if (!(o instanceof com.futuredyme.Data.Generic.Services.ServiceProductTypeClosure that)) return false;

            return depth == that.depth && Objects.equals(ancestor, that.ancestor) && Objects.equals(descendant, that.descendant);
        }
    }



