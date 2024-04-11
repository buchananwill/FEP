package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CreateEntityFromDto {

    public static <
            E extends SelfSerializing<E, W, I> & EntityWithType<E, T, DT>,
            T extends LongIdentifiable & SelfSerializing<T, DT, Long> & TypeFor<E, T, DT>,
            W extends DtoWrapper<E, W, I>, I,
            DT extends TypeDto<T, DT>
            > Map<I, E> createEntitiesWithType(
            List<W> unPersistedEntityDtoList,
            JpaRepository<T, Long> typeRepository,
            Function<W, DT> dtoTypeAccessor,
            Function<W, E> entityConstructor,
            BiConsumer<E, T> entityTypeSetter,
            BaseBatchService<T, DT, Long> batchingServiceForType) {
        List<DT> types = unPersistedEntityDtoList.stream().map(dtoTypeAccessor).toList();
        Map<Long, DT> incomingIdMap = MappingFunctions.mapIdsToEntities(types);
        List<DT> entitiesFromDtoList = batchingServiceForType.createAndSaveEntitiesFromDtoList(types);
        Map<Long, DT> longDTMap = MappingFunctions.mapIdsToEntities(entitiesFromDtoList);
        Map<String, DT> nameMap = entitiesFromDtoList.stream().collect(Collectors.toMap(
                HasName::getName,
                Function.identity()
        ));
        Map<Long, T> typeMap = typeRepository.findAllById(longDTMap.keySet()).stream().collect(Collectors.toMap(
                T::getId,
                Function.identity()
        ));
        Map<I, E> transientIdToEntityMap = new HashMap<>();
        unPersistedEntityDtoList.forEach(dto -> {
            E entity =  entityConstructor.apply(dto);
            T type = typeMap.get(dtoTypeAccessor.apply(dto).getId());
            if (type == null) {
                String name = incomingIdMap.get(dtoTypeAccessor.apply(dto).getId()).getName();
                DT dt = nameMap.get(name);
                type = typeMap.get(dt.getId());
            }
            entityTypeSetter.accept(entity, type);

            transientIdToEntityMap.put(dto.getId(), entity);

        });
        return transientIdToEntityMap;
    }
}
