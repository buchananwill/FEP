package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeDomainRepository extends JpaRepository<KnowledgeDomain, Long> {
    List<KnowledgeDomain> findByServiceCategory_Id(Long id);

    List<KnowledgeDomain> findByServiceCategory_NameIgnoreCase(String name);
}