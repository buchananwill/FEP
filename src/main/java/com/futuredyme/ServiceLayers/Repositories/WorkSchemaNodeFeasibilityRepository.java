package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.WorkSchemaNodeFeasibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkSchemaNodeFeasibilityRepository extends JpaRepository<WorkSchemaNodeFeasibility, Long>, JpaSpecificationExecutor<WorkSchemaNodeFeasibility> {

    // 28/8/24 - commented out while debugging feasibility report fetching.
//    @Query("""
//    select wsnf from WorkSchemaNodeFeasibility wsnf
//    join fetch FeasibilityReport fr on wsnf.feasibilityReport = fr
//    join fetch WorkSchemaNodeFeasibility wsnfp on wsnf.parent = wsnfp
//    join fetch WorkSchemaNode wsn on wsn = wsnf.workSchemaNode
//    join fetch CycleSubspanGroupSnapshot csgs on csgs.workSchemaNodeFeasibility = wsnf
//    join fetch CycleSubspanGroupSnapshot csgsfr on csgsfr.feasibilityReport = fr
//    where fr.id = :id
//    """)
    List<WorkSchemaNodeFeasibility> findByFeasibilityReport_Id(@Param("id") Long id);

    @Query("""
    select wsnf from WorkSchemaNodeFeasibility wsnf
    join FeasibilityReport fr on wsnf.feasibilityReport = fr
    join fetch WorkSchemaNode wsn on wsn = wsnf.workSchemaNode
    where fr.id = :id and wsnf.parent is null
    """)
    List<WorkSchemaNodeFeasibility> findByFeasibilityReport_IdAndParentNull(@Param("id") Long id);
}