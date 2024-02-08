package com.futuredyme.Data.Generic.Physical.Product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductComponentRepository extends JpaRepository<ProductComponent, Long> {

    List<ProductComponent> findProductComponentsByProductId(Long productId);

}