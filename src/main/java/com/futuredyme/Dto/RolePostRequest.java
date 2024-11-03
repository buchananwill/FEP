package com.futuredyme.Dto;

import lombok.Getter;

import java.util.List;

@Getter
public class RolePostRequest<T> {

    private final T baseEntity;
    private final List<SuitabilitySummaryDto> suitabilities;
    private final List<AvailabilitySummaryDto> availabilities;

    public RolePostRequest(T baseEntity, List<SuitabilitySummaryDto> suitabilities, List<AvailabilitySummaryDto> availabilities) {
        this.baseEntity = baseEntity;
        this.suitabilities = suitabilities;
        this.availabilities = availabilities;
    }

}
