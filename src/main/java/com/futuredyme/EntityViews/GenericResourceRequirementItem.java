package com.futuredyme.EntityViews;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.ResourceRequirementItemWithoutIndex;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeClassificationBasedCache;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public class GenericResourceRequirementItem<T> implements ResourceRequirementItemWithClassification<T> {
    private final Integer workTaskTypeIndex;
    private final Long workTaskTypeId;
    private final Long resourceRequirementItemId;
    private final Long resourceRoleTypeId;
    private final List<Long> baseEntitySubset;
    private final Integer classificationSetId;

    public GenericResourceRequirementItem(
            Integer workTaskTypeIndex,
            Long workTaskTypeId,
            Long resourceRequirementItemId,
            Long resourceRoleTypeId,
            List<Long> baseEntitySubset,
            Integer classificationSetId
    ) {
        this.workTaskTypeIndex = workTaskTypeIndex;
        this.workTaskTypeId = workTaskTypeId;
        this.resourceRequirementItemId = resourceRequirementItemId;
        this.resourceRoleTypeId = resourceRoleTypeId;
        this.baseEntitySubset = List.copyOf(baseEntitySubset);
        this.classificationSetId = classificationSetId;
    }



    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        GenericResourceRequirementItem<?> that = (GenericResourceRequirementItem<?>) obj;
        return Objects.equals(this.workTaskTypeIndex, that.workTaskTypeIndex) &&
                Objects.equals(this.workTaskTypeId, that.workTaskTypeId) &&
                Objects.equals(this.resourceRequirementItemId, that.resourceRequirementItemId) &&
                Objects.equals(this.resourceRoleTypeId, that.resourceRoleTypeId) &&
                Objects.equals(this.baseEntitySubset, that.baseEntitySubset) &&
                Objects.equals(this.classificationSetId, that.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTaskTypeIndex, workTaskTypeId, resourceRequirementItemId, resourceRoleTypeId, baseEntitySubset, classificationSetId);
    }

    @Override
    public String toString() {
        return "GenericResourceRequirementItemRecord[" +
                "workTaskTypeIndex=" + workTaskTypeIndex + ", " +
                "workTaskTypeId=" + workTaskTypeId + ", " +
                "resourceRequirementId=" + resourceRequirementItemId + ", " +
                "resourceRoleTypeId=" + resourceRoleTypeId + ", " +
                "baseEntitySubset=" + baseEntitySubset + ", " +
                "classificationSetId=" + classificationSetId + ']';
    }

    public static <T> Function<ResourceRequirementItemWithoutIndex, ResourceRequirementItemWithClassification<T>> getFactoryFunction(WorkTaskTypeClassificationBasedCache taskTypeCache) {
        return dto -> {
            int wttIndex = taskTypeCache.getWorkTaskTypeIndexDto(dto.getWorkTaskTypeId()).getZeroIndexed();
            return new GenericResourceRequirementItem<>(
                    wttIndex,
                    dto.getId(),
                    dto.getResourceRequirementItemId(),
                    dto.getResourceRoleTypeId(),
                    dto.getBaseEntitySubsetIdList(),
                    taskTypeCache.getPartyClassificationIndex(wttIndex)
            );
        };
    }



}
