package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalTime;
import java.util.List;

public interface CycleSubspanRepository extends JpaRepository<CycleSubspan, Long>, JpaSpecificationExecutor<CycleSubspan> {

    @EntityGraph(value = CycleSubspan.GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    List<CycleSubspan> findByCycle_Id(Long id);

    List<CycleSubspan> findByCycle(Cycle parentCycle);

    List<CycleSubspan> findByTimeSpan_StartTimeDivision_InstantAfterAndTimeSpan_EndTimeDivision_InstantBefore(LocalTime instant, LocalTime instant1);

    List<CycleSubspan> findByTimeSpan_StartTimeDivision_InstantGreaterThanEqualAndTimeSpan_EndTimeDivision_InstantLessThanEqual(LocalTime instant, LocalTime instant1);
}