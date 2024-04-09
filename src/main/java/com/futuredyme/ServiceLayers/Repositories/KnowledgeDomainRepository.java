package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface KnowledgeDomainRepository extends JpaRepository<KnowledgeDomain, Long>, JpaSpecificationExecutor<KnowledgeDomain> {
    List<KnowledgeDomain> findByServiceCategory_Id(Long id);

    List<KnowledgeDomain> findByServiceCategory_NameIgnoreCase(String name);

    Optional<KnowledgeDomain> findByServiceCategory_IdAndName(Long id, String name);
}