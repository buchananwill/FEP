package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.function.Function;

public interface IdToEntitiesMapper {

    Organization getOrganization(Long id);
    WorkSchemaNode getWorkSchemaNode(Long id);
    CycleSubspanGroup getCycleSubspanGroup(Long id);

}
