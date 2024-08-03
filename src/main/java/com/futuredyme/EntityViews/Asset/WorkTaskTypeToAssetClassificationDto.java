package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link WorkTaskTypeToAssetClassification}
 */
public class WorkTaskTypeToAssetClassificationDto implements Serializable {
    private final WorkTaskTypeDto workTaskType;
    private final Long classificationSetId;

    public WorkTaskTypeToAssetClassificationDto(WorkTaskTypeDto workTaskType, Long classificationSetId) {
        this.workTaskType = workTaskType;
        this.classificationSetId = classificationSetId;
    }

    public WorkTaskTypeDto getWorkTaskType() {
        return workTaskType;
    }

    public Long getClassificationSetId() {
        return classificationSetId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkTaskTypeToAssetClassificationDto entity = (WorkTaskTypeToAssetClassificationDto) o;
        return Objects.equals(this.workTaskType, entity.workTaskType) &&
                Objects.equals(this.classificationSetId, entity.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTaskType, classificationSetId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "workTaskType = " + workTaskType + ", " +
                "classificationSetId = " + classificationSetId + ")";
    }
}