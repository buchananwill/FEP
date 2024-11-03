package com.futuredyme.Dto;

import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class RolePostRequest<T> {

    private final T baseEntity;
    private final Map<String, RoleData> roleDataMap;

    public RolePostRequest(T baseEntity, Map<String, RoleData> roleDataMap) {
        this.baseEntity = baseEntity;
        this.roleDataMap = roleDataMap;
    }

    public static record RoleData(List<SuitabilitySummaryDto> suitabilities, List<AvailabilitySummaryDto> availabilities) {
    }

}
