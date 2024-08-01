package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CycleSubspanRepository extends JpaRepository<CycleSubspan, Long>, JpaSpecificationExecutor<CycleSubspan> {

    @EntityGraph(CycleSubspan.GRAPH)
    List<CycleSubspan> findByParentCycle_Id(Long id);

    List<CycleSubspan> findByParentCycle(Cycle parentCycle);
}