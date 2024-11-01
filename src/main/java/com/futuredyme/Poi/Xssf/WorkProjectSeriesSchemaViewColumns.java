package com.futuredyme.Poi.Xssf;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public enum WorkProjectSeriesSchemaViewColumns {

    TASK_TYPE_NAME, KNOWLEDGE_DOMAIN_NAME, KNOWLEDGE_LEVEL_NAME;

    public static final List<Function<WorkProjectSeriesSchema, String>> COLUMN_MAPPINGS = List.of(
            wpss -> wpss.getWorkTaskType().getName(),
            wpss -> wpss.getKnowledgeDomain().getName(),
            wpss -> Optional.ofNullable(wpss.getKnowledgeLevel()).map(KnowledgeLevel::getName).orElse("")
    );
}
