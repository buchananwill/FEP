package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.Cycle;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CycleRepository extends JpaRepository<Cycle, Long>, JpaSpecificationExecutor<Cycle> {

    @EntityGraph(value = Cycle.COMPLETE_CYCLE_MODEL)
    @Override
    default @NotNull List<Cycle> findAll() {
        return List.of();
    }
}