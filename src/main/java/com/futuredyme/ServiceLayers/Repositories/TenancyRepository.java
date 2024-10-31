package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Public.Tenancy;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TenancyRepository extends EntityGraphJpaRepository<Tenancy, Long>, JpaSpecificationExecutor<Tenancy> {
    Tenancy findByEmailAndActiveTrue(String email);
}