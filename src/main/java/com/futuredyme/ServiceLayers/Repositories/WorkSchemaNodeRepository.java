package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkSchemaNodeRepository extends JpaRepository<WorkSchemaNode, Long>, JpaSpecificationExecutor<WorkSchemaNode> {

    @Query("SELECT wsn FROM WorkSchemaNode wsn " +
            "WHERE wsn.id IN (" +
            "  SELECT wsc.child.id FROM WorkSchemaClosure wsc " +
            "  GROUP BY wsc.child.id " +
            "  HAVING COUNT(wsc.child.id) = 1" +
            ") " +
            "AND wsn.id NOT IN (" +
            "  SELECT wsn2.id FROM WorkSchemaNode wsn2 " +
            "  LEFT JOIN WorkSchemaNodeAssignment wsna ON wsn2.id = wsna.workSchemaNodeId " +
            "  GROUP BY wsn2.id " +
            "  HAVING COUNT(wsna.workSchemaNodeId) <> :assignmentCount" +
            ")")
    List<WorkSchemaNode> findNodesWithOneParentAndExactAssignmentCount(@Param("assignmentCount") long assignmentCount);

    @EntityGraph(value = WorkSchemaNode.WORK_SCHEMA_NODE_GRAPH)
    @Override
    @NotNull List<WorkSchemaNode> findAllById(@NotNull Iterable<Long> longs);

    @EntityGraph(value = WorkSchemaNode.WORK_SCHEMA_NODE_GRAPH)
    @Override
    @NotNull
    Optional<WorkSchemaNode> findById(@NotNull Long workSchemaNodeId);

    @EntityGraph(value = WorkSchemaNode.WORK_SCHEMA_NODE_GRAPH_WITH_CHILDREN)
    @Query("""
        SELECT wsn FROM WorkSchemaNode wsn 
        WHERE wsn.id IN (
            SELECT wsn_in_tree.id FROM WorkSchemaNode wsn_in_tree 
            JOIN WorkSchemaClosure wsc on wsc.child = wsn_in_tree 
            JOIN WorkSchemaNodeAssignment wsna on wsna.workSchemaNodeId = wsc.parent.id            
        )
"""
    )
    List<WorkSchemaNode> findNodesInAllocationTreeAndFetchClosuresAsParent();

    List<WorkSchemaNode> findByWorkProjectSeriesSchema_WorkType_KnowledgeLevel_KnowledgeLevelSeries_IdAndWorkProjectSeriesSchema_WorkType_WorkTypeCategory_Name(Long id, String name);

    List<WorkSchemaNode> findByNameIn(Collection<String> names);
}