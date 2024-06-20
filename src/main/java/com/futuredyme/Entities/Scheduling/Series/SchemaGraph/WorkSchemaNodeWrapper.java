package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;

import java.util.List;

public interface WorkSchemaNodeWrapper {

    List<WorkProjectSeriesSchema> resolveNode();
}
