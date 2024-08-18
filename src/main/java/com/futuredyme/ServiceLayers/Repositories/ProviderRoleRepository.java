package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProviderRoleRepository extends JpaRepository<ProviderRole, Long>, JpaSpecificationExecutor<ProviderRole> {
    long countByKnowledgeDomain(KnowledgeDomain knowledgeDomain);

    List<ProviderRole> findByName(String name);

    List<ProviderRole> findByNameLike(String name);
}