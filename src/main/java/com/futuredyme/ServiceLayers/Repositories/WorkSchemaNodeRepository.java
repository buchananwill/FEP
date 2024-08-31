package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkSchemaNodeRepository extends JpaRepository<WorkSchemaNode, Long>, JpaSpecificationExecutor<WorkSchemaNode> {

    @Query("SELECT wsn FROM WorkSchemaNode wsn " +
            "WHERE wsn.id IN (" +
            "  SELECT wsc.child.id FROM WorkSchemaClosure wsc " +
            "  GROUP BY wsc.child.id " +
            "  HAVING COUNT(wsc.child.id) = 1" +
            ") " +
            "AND wsn.id NOT IN (" +
            "  SELECT wsn2.id FROM WorkSchemaNode wsn2 " +
            "  LEFT JOIN WorkSchemaNodeAssignment wsna ON wsn2.id = wsna.workSchemaNode.id " +
            "  GROUP BY wsn2.id " +
            "  HAVING COUNT(wsna.workSchemaNode.id) <> :assignmentCount" +
            ")")
    List<WorkSchemaNode> findNodesWithOneParentAndExactAssignmentCount(@Param("assignmentCount") long assignmentCount);


    List<WorkSchemaNode> findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_KnowledgeLevelSeries_Id(Long id);

    List<WorkSchemaNode> findByKnowledgeLevel_KnowledgeLevelSeries_IdAndWorkProjectSeriesSchema_WorkTaskType_Name_Name(Long id, String name);

    List<WorkSchemaNode> findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_KnowledgeLevelSeries_IdAndWorkProjectSeriesSchema_WorkTaskType_Name_Name(Long id, String name);
}