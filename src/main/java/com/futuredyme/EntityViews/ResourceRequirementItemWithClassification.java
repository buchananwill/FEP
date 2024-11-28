package com.futuredyme.EntityViews;

public interface ResourceRequirementItemWithClassification<T> {
    Integer getClassificationSetId();

    Long getResourceRequirementItemId();

    Long getWorkTaskTypeId();

    Long getResourceRoleTypeId();

    Integer getWorkTaskTypeIndex();
}
