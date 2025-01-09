package com.futuredyme.Poi.Xssf;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public enum WorkProjectSeriesSchemaViewColumns {

    WORK_TYPE_CATEGORY, KNOWLEDGE_DOMAIN_NAME, KNOWLEDGE_LEVEL_NAME;

    public static final List<Function<WorkProjectSeriesSchema, String>> COLUMN_MAPPINGS = List.of(
            wpss -> wpss.getWorkType().getWorkTypeCategoryName(),
            wpss -> wpss.getKnowledgeDomain().getName(),
            wpss -> Optional.ofNullable(wpss.getKnowledgeLevel()).map(KnowledgeLevel::getName).orElse("")
    );
}
