package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeDomainRepository extends JpaRepository<KnowledgeDomain, Long> {
}