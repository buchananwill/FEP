package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.List;

public record ClassificationDto<T, U> (
        Integer hashcode, // all lower case avoids conflict??
        Long id,
        String type,
        U metaType,
        List<T> members,
        Integer bandwidth,
        Class<T> tClass
) implements LongIdentifiable {

    @Override
    public Long getId() {
        return id();
    }
}
