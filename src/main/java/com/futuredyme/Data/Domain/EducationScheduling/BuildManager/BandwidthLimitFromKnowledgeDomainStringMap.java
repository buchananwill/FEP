package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

public class BandwidthLimitFromKnowledgeDomainStringMap implements WorkProjectSeriesSchemaBandwidthLimitSource {

    private final Map<String, Integer> hyperparameterMap;

    private final int fallbackValue;

    public BandwidthLimitFromKnowledgeDomainStringMap(@NotNull Map<String, Integer> hyperparameterMap, int fallbackValue) {
        this.hyperparameterMap = hyperparameterMap;
        this.fallbackValue = fallbackValue;
    }

    @Override
    public int getBandwidthLimit(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return Optional.ofNullable(hyperparameterMap.get(workProjectSeriesSchema.getKnowledgeDomain().getName())).orElse(fallbackValue);
    }
}
