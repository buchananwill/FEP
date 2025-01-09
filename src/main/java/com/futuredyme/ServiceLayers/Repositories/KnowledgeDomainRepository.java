package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface KnowledgeDomainRepository extends JpaRepository<KnowledgeDomain, Long>, JpaSpecificationExecutor<KnowledgeDomain> {

    List<KnowledgeDomain> findByNameIn(Collection<String> names);
}