package com.futuredyme.ServiceLayers.Repositories;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.function.Function;

public class SpecificationUtils {

    public static <T> Specification<T> createSpecification(Function<Root<T>, Path<?>> rootPathFunction, Object variable) {
        return (root, query, criteriaBuilder) -> {
            if (variable ==null) {
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
            }
            Path<?> apply = rootPathFunction.apply(root);
            return criteriaBuilder.equal(apply, variable);
        };
    }

    // New method for 'in' checks with collections
    public static <T, ID> Specification<T> createSpecificationIn(Function<Root<T>, Path<ID>> rootPathFunction, Collection<ID> collection) {
        return (root, query, criteriaBuilder) -> {
            if (collection == null || collection.isEmpty()) {
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true)); // No filtering if the collection is null or empty
            }
            Path<ID> path = rootPathFunction.apply(root);
            return path.in(collection); // Apply 'in' condition
        };
    }


    static <T> Specification<T> includeNullSpecification(Object criteriaInput, Specification<T> notNullInputSpecification) {
        if (criteriaInput==null) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        } else return notNullInputSpecification;
    }

}
