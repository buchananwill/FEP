package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Interfaces.HasColor;
import com.futuredyme.Entities.Interfaces.HasColorRelation;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;

public class SpecificationUtils {

    public static <T, U> Specification<T> createSpecification(Function<Root<T>, Path<U>> rootPathFunction, U variable) {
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

    public static <T, U> Specification<T> createSpecificationWithOptional(Function<Root<T>, Path<U>> rootPathFunction, @NotNull Optional<U> variable) {
        return createSpecification(rootPathFunction, variable.orElse(null));
    }

    public static <T extends HasColorRelation> Specification<T> createColorSpecification(Class<T> clazz, @Nullable HasColor colorOrNull) {
        return SpecificationUtils.createSpecification(root -> root.get("color"), colorOrNull);
    }

    public static <T> Specification<T> matchNothing() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.disjunction();
    }

}
