package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CreateEntityFromDto {

    public static <E extends SelfSerializing<E, W> & LongIdentifiable, T extends LongIdentifiable, W extends DtoWrapper<E, W>> Map<Long, E> createEntitiesWithType(
            List<W> unPersistedEntityDtoList,
            JpaRepository<T, Long> typeRepository,
            Function<W, Long> dtoTypeAccessor,
            Function<W, E> entityConstructor,
            BiConsumer<E, T> entityTypeSetter
    ) {
        List<Long> typeIds = unPersistedEntityDtoList.stream().map(dtoTypeAccessor).toList();
        Map<Long, T> typeMap = typeRepository.findAllById(typeIds).stream().collect(Collectors.toMap(
                T::getId,
                Function.identity()
        ));
        Map<Long, E> transientIdToEntityMap = new HashMap<>();
        unPersistedEntityDtoList.forEach(dto -> {
            E entity =  entityConstructor.apply(dto);
            T type = typeMap.get(dtoTypeAccessor.apply(dto));
            entityTypeSetter.accept(entity, type);

            transientIdToEntityMap.put(dto.getId(), entity);

        });
        return transientIdToEntityMap;
    }
}
