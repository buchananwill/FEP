package com.futuredyme.Dto.Generic.Graph;

import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.io.Serializable;


public record DataNodeDto<T extends Identifiable<?>>(T data, Long id, Integer distanceFromRoot) implements NodeDto, Serializable, LongIdentifiable {
    @Override
    public Long getId() {
        return id();
    }

    @Override
    public String toString() {
        return "DataNodeDto[" +
                "data=" + data + ", " +
                "id=" + id + ", " +
                "distanceFromRoot=" + distanceFromRoot + ']';
    }


}
