package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProviderRoleRepository extends JpaRepository<ProviderRole, Long> {
    long countByKnowledgeDomain(KnowledgeDomain knowledgeDomain);

    List<ProviderRole> findByName(String name);

    List<ProviderRole> findByNameLike(String name);
}