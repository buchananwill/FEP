package com.futuredyme.EntityViews;

public interface ResourceRequirementItemWithClassification<T> {
    Long getClassificationSetId();

    Long getResourceRequirementItemId();

    Long getWorkTaskTypeId();

    Long getResourceRoleTypeId();

    Integer getWorkTaskTypeIndex();
}
