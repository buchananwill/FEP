package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Time.CycleSubspanJoin;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CycleSubspanJoinRepository extends JpaRepository<CycleSubspanJoin, Long>, JpaSpecificationExecutor<CycleSubspanJoin> {
    @EntityGraph(value = CycleSubspanJoin.CYCLE_SUBSPAN_JOINS_GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    @Query("select csj from CycleSubspanJoin csj " +
            "join fetch CycleSubspanGroup csg on csj.cycleSubspanGroup = csg " +
            "join fetch CycleSubspan cs on csj.cycleSubspan = cs")
    List<CycleSubspanJoin> findAllWithGraph();

    @EntityGraph(value = CycleSubspanJoin.CYCLE_SUBSPAN_JOINS_GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    @Query("select csj from CycleSubspanJoin csj " +
            "join fetch CycleSubspanGroup csg on csj.cycleSubspanGroup = csg " +
            "join fetch CycleSubspan cs on csj.cycleSubspan = cs " +
            "where cs.parentCycle.id = :cycleId")
    List<CycleSubspanJoin> findAllWithGraph(Long cycleId);


}