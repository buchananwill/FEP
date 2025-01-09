package com.futuredyme.EntityViews;

import com.futuredyme.EntityViews.Party.ResourceRequirementItemWithoutIndex;
import lombok.Getter;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

@Getter
public class GenericResourceRequirementItem implements ResourceRequirementItemWithClassification {
    private final Integer workTypeIndex;
    private final Long workTypeId;
    private final Long resourceRequirementItemId;
    private final Long resourceRoleTypeId;
    private final List<Long> baseEntitySubset;
    private final Integer classificationSetId;

    public GenericResourceRequirementItem(
            Integer workTypeIndex,
            Long workTypeId,
            Long resourceRequirementItemId,
            Long resourceRoleTypeId,
            List<Long> baseEntitySubset,
            Integer classificationSetId
    ) {
        this.workTypeIndex = workTypeIndex;
        this.workTypeId = workTypeId;
        this.resourceRequirementItemId = resourceRequirementItemId;
        this.resourceRoleTypeId = resourceRoleTypeId;
        this.baseEntitySubset = List.copyOf(baseEntitySubset);
        this.classificationSetId = classificationSetId;
    }



    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        GenericResourceRequirementItem that = (GenericResourceRequirementItem) obj;
        return Objects.equals(this.workTypeIndex, that.workTypeIndex) &&
                Objects.equals(this.workTypeId, that.workTypeId) &&
                Objects.equals(this.resourceRequirementItemId, that.resourceRequirementItemId) &&
                Objects.equals(this.resourceRoleTypeId, that.resourceRoleTypeId) &&
                Objects.equals(this.baseEntitySubset, that.baseEntitySubset) &&
                Objects.equals(this.classificationSetId, that.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTypeIndex, workTypeId, resourceRequirementItemId, resourceRoleTypeId, baseEntitySubset, classificationSetId);
    }

    @Override
    public String toString() {
        return "GenericResourceRequirementItemRecord[" +
                "workTypeIndex=" + workTypeIndex + ", " +
                "workTypeId=" + workTypeId + ", " +
                "resourceRequirementId=" + resourceRequirementItemId + ", " +
                "resourceRoleTypeId=" + resourceRoleTypeId + ", " +
                "baseEntitySubset=" + baseEntitySubset + ", " +
                "classificationSetId=" + classificationSetId + ']';
    }

    public static <T> Function<ResourceRequirementItemWithoutIndex, ResourceRequirementItemWithClassification> getFactoryFunction(Function<Integer, Integer> workTypeZeroIndexedToClassificationZeroIndexed, Function<Long, Integer> workTypeIdToZeroIndexed) {
        return dto -> {
            int wttIndex = workTypeIdToZeroIndexed.apply(dto.getWorkTypeId());
            return new GenericResourceRequirementItem(
                    wttIndex,
                    dto.getId(),
                    dto.getResourceRequirementItemId(),
                    dto.getResourceRoleTypeId(),
                    dto.getBaseEntitySubsetIdList(),
                    workTypeZeroIndexedToClassificationZeroIndexed.apply(wttIndex)
            );
        };
    }



}
