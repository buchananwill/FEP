package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.EntityViews.Asset.WorkTaskTypeToAssetClassificationSet;
import jakarta.validation.constraints.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * TODO: Remove this class as it is duplicating the work of {@link WorkTaskTypeToAssetClassificationSet} and {@link com.futuredyme.EntityViews.Party.WorkTaskTypeToPartyClassificationSet}
 * */
public class WorkTaskTypeClassification<U> extends AbstractClassification<WorkTaskType, U, Set<ResourceRequirementItem>> {
    private final Set<WorkTaskType> setOfT;
    private Map.Entry<Map<ResourceRequirementItem, Set<U>>, Set<WorkTaskType>> classificationEntry;
    private final Set<U> setOfU;
    private final Set<ResourceRequirementItem> classificationReference;

    public WorkTaskTypeClassification(Set<WorkTaskType> tSet, Set<U> uSet) {
        this.setOfT = tSet;
        this.setOfU = uSet;
        this.classificationReference = tSet.stream().map(WorkTaskType::getResourceRequirementItems).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    public Set<WorkTaskType> getSetOfT() {
        return setOfT;
    }

    @Override
    public @NotNull Set<ResourceRequirementItem> getClassificationReference() {
        return classificationReference;
    }

    public Set<U> getSetOfU() {
        return setOfU;
    }


    public static WorkTaskTypeClassification<Asset> asset(WorkTaskTypeToAssetClassificationSet workTaskTypeToAssetClassificationSet) {
        return new WorkTaskTypeClassification<>(
                workTaskTypeToAssetClassificationSet.getSetOfT(),
                workTaskTypeToAssetClassificationSet.getSetOfU()
        );
    }
}
