package com.futuredyme.Data.Generic.Physical.Product.Component;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Profile("update-workshop")
public interface ProductComponentStateRepository extends JpaRepository<ProductComponentState, Long> {
    List<ProductComponentState> findProductComponentStatesByProductId(Long productId);
}