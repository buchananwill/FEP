package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

public class BandwidthLimitFromKnowledgeDomainStringMap implements WorkTaskTypeBandwidthLimitSource {

    private final Map<String, Integer> hyperparameterMap;

    private final int fallbackValue;

    public BandwidthLimitFromKnowledgeDomainStringMap(@NotNull Map<String, Integer> hyperparameterMap, int fallbackValue) {
        this.hyperparameterMap = hyperparameterMap;
        this.fallbackValue = fallbackValue;
    }

    @Override
    public int getAbsoluteBandwidthLimit(WorkTaskType workTaskType) {
        return Optional.ofNullable(hyperparameterMap.get(workTaskType.getKnowledgeDomain().getName())).orElse(fallbackValue);
    }
}
