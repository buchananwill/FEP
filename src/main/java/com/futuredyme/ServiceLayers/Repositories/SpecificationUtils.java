package com.futuredyme.ServiceLayers.Repositories;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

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

    static <T> Specification<T> includeNullSpecification(Object criteriaInput, Specification<T> notNullInputSpecification) {
        if (criteriaInput==null) {
            return (root, query, criteriaBuilder) -> criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        } else return notNullInputSpecification;
    }

}
