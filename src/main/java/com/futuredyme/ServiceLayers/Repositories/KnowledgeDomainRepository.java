package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeDomainRepository extends JpaRepository<KnowledgeDomain, Long> {
}