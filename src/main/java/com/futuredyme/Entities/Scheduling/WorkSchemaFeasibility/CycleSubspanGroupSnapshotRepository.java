package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CycleSubspanGroupSnapshotRepository extends JpaRepository<CycleSubspanGroupSnapshot, Long> {

  @Query("""
       select csgs from CycleSubspanGroupSnapshot csgs
       join fetch WorkSchemaNodeFeasibility wsnf on csgs.workSchemaNodeFeasibility = wsnf
       join fetch FeasibilityReport fr on wsnf.feasibilityReport = fr
       join fetch CycleSubspanGroupSnapshot csgsfr on csgsfr.feasibilityReport = fr
       where wsnf in :wsnCollection
""")
  List<CycleSubspanGroupSnapshot> findByWorkSchemaNodeFeasibilityIn(@Param("wsnCollection") Collection<WorkSchemaNodeFeasibility> workSchemaNodeFeasibilities);
}