package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.Interfaces.Identifiable;

public record GenericTableRow<T>(
        String id,
        T data,
        String entityClass
) {
    public static String createId(Identifiable<?> entity, String entityClass) {
        return String.format("%s:%s", entityClass, entity.getId().toString());
    }

    public static String createIdWithSuffix(Identifiable<?> entity, String entityClass, Integer suffix) {
        return String.format("%s:%s:%s", entityClass, entity.getId().toString(), suffix);
    }

}
