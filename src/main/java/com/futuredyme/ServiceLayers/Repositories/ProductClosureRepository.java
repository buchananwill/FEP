package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Physical.Product.ProductClosure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductClosureRepository extends JpaRepository<ProductClosure, Long> {
}