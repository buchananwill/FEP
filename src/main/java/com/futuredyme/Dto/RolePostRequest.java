package com.futuredyme.Dto;

import java.util.List;

public class RolePostRequest<T> {

    private final T baseEntity;

    private final List<SuitabilityPostRequest> suitabilities;
    private final List<AvailabilityPostRequest> availabilities;

    public RolePostRequest(T baseEntity, List<SuitabilityPostRequest> suitabilities, List<AvailabilityPostRequest> availabilities) {
        this.baseEntity = baseEntity;
        this.suitabilities = suitabilities;
        this.availabilities = availabilities;
    }

    public List<AvailabilityPostRequest> getAvailabilities() {
        return availabilities;
    }

    public List<SuitabilityPostRequest> getSuitabilities() {
        return suitabilities;
    }

    public T getBaseEntity() {
        return baseEntity;
    }
}
