package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface CycleSubspanGroupRepository extends JpaRepository<CycleSubspanGroup, UUID>, JpaSpecificationExecutor<CycleSubspanGroup> {
}