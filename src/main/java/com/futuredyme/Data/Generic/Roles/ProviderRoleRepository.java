package com.futuredyme.Data.Generic.Roles;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRoleRepository extends JpaRepository<ProviderRole, Long> {
    long countByKnowledgeDomain(KnowledgeDomain knowledgeDomain);
}