package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Services.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    ServiceCategory findByName(String name);

    ServiceCategory findByNameIgnoreCase(String name);
}