package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public abstract class TaskSourceMetricVisitor {
    protected final IdToEntitiesMapper idToEntitiesMapper;
    protected final Organization organization;

    public TaskSourceMetricVisitor(IdToEntitiesMapper idToEntitiesMapper, Organization organization) {
        this.idToEntitiesMapper = idToEntitiesMapper;
        this.organization = organization;
    }

    protected @NotNull String getOrgWsnConcatId(WorkSchemaNode workSchemaNode) {
        return String.format("%s:%s", organization.getId(), workSchemaNode.getId());
    }

    protected WorkSchemaNode getWorkSchemaNode(WorkSchemaNodeTaskSource workSchemaNodeTaskSource) {
        return idToEntitiesMapper.getWorkSchemaNode(workSchemaNodeTaskSource.getWorkSchemaNodeId());
    }

    protected abstract Map<String, TaskSourceEntity> getOrgIdNodeIdMap();
}
