package com.futuredyme.EntityViews;

public interface ResourceRoleSuitability<T> {

    Long getBaseResourceId();
    Long getResourceRequirementItemId();
    Long getWorkTaskTypeId();
    Long getRoleTypeId();

    Integer getWorkTaskTypeIndex();
}
