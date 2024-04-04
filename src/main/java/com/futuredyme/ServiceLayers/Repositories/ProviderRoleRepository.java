package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProviderRoleRepository extends JpaRepository<ProviderRole, Long> {
    long countByKnowledgeDomain(KnowledgeDomain knowledgeDomain);

    List<ProviderRole> findByName(String name);

    List<ProviderRole> findByNameLike(String name);
}