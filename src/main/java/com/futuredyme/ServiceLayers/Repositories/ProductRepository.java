package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Physical.Product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}