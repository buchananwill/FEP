package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Services.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
}