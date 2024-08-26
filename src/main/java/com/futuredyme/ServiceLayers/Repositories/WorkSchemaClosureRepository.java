package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface WorkSchemaClosureRepository extends JpaRepository<WorkSchemaClosure, Long>, JpaSpecificationExecutor<WorkSchemaClosure> {
    long deleteByParentInOrChildIn(Collection<WorkSchemaNode> parents, Collection<WorkSchemaNode> children);

    long deleteByParent_IdInOrChild_IdIn(Collection<Long> parentIds, Collection<Long> childIds);

    long deleteByParent_IdIn(Collection<Long> ids);

    long deleteByChild_IdIn(Collection<Long> ids);

    List<WorkSchemaClosure> findByParent_IdIn(Collection<Long> ids);

    List<WorkSchemaClosure> findByChild_IdIn(Collection<Long> ids);
}