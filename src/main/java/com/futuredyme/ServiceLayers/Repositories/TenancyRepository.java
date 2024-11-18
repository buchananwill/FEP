package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Public.Tenancy;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TenancyRepository extends EntityGraphJpaRepository<Tenancy, Long>, JpaSpecificationExecutor<Tenancy> {

    Optional<Tenancy> findByActiveTrueAndEmail(String email);

    List<Tenancy> findBySchemaName(String schemaName);
}