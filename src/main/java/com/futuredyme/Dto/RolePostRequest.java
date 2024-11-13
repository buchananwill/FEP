package com.futuredyme.Dto;

import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class RolePostRequest<T> {

    private final T baseEntity;
    private final Map<String, RoleData> roleDataMap;

    /**
     * roleDataMap is keyed by the names of the RoleTypes, grouping the suitabilities and availabilities according to the relevant RoleType name.
     * */
    public RolePostRequest(T baseEntity, Map<String, RoleData> roleDataMap) {
        this.baseEntity = baseEntity;
        this.roleDataMap = roleDataMap;
    }

    public record RoleData(List<SuitabilitySummaryDto> suitabilities, List<AvailabilitySummaryDto> availabilities) {
    }

}
