package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Roles.Party.ProviderRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRoleRepository extends JpaRepository<ProviderRole, Long> {
    long countByKnowledgeDomain(KnowledgeDomain knowledgeDomain);
}