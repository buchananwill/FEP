package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    ServiceCategory findByName(String name);

    ServiceCategory findByNameIgnoreCase(String name);
}