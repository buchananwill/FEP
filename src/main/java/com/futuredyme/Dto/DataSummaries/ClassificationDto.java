package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.List;

public record ClassificationDto (
        Integer hashcode, // all lower case avoids conflict??
        Long id,
        String type,
        List<Long> memberIdList,
        String classificationReferenceType,
        Long classificationReferenceId,
        Integer bandwidth
) implements LongIdentifiable {

    @Override
    public Long getId() {
        return id();
    }
}
