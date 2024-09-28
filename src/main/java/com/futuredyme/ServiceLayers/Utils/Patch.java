package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class Patch {
    public static <S extends SelfSerializing<S, U, T>, T, U extends DtoWrapper<S, U, T>, V extends Identifiable<W>, W> void setFieldFromIdReference(
            Set<W> referencedEntities,
            Set<S> entitiesNeedingReferenceUpdate,
            @NotNull Map<T, U> idToDtoMap,
            JpaRepository<V, W> vwJpaRepository,
            Function<U, W> referenceIdAccessor,
            BiConsumer<S, V> referenceSetter
    ) {
        Map<W, V> longPartyMap = MappingFunctions.mapIdsToEntities(vwJpaRepository.findAllById(referencedEntities));
        for (S sEntity : entitiesNeedingReferenceUpdate) {
            U assetDto = idToDtoMap.get(sEntity.getId());
            V vEntity = longPartyMap.get(referenceIdAccessor.apply(assetDto));
            referenceSetter.accept(sEntity, vEntity);
        }
    }

    public static <E extends EntityWithType<E,T, D>, T extends TypeFor<E,T, D>, D extends TypeDto<T, D>> E patchTypeOfEntity(E entity, T type) {
        entity.setType(type);
        return entity;
    }

    public static <E extends Nameable & SelfSerializing<E, D, I>, D extends DtoWrapper<E, D, I> & HasName, I> E patchEntityName(E entity, D dto) {
        entity.setName(dto.getName());
        return entity;
    }

    public static <Dto, Entity> void applyIfPresentAndDifferent(Supplier<Dto> dtoSupplier, Function<Dto, Entity> hydrator, Supplier<Entity> entitySupplier, Consumer<Entity> entityConsumer) {
        Optional.ofNullable(dtoSupplier.get()).map(hydrator).ifPresent(compareAndConsume(entitySupplier, entityConsumer));
    }


    public static <Dto, Entity> void applyIfNullOrDifferent(Supplier<Dto> dtoSupplier, Function<Dto, Entity> hydrator, Supplier<Entity> entitySupplier, Consumer<Entity> entityConsumer) {
        Optional.ofNullable(dtoSupplier.get()).map(hydrator).ifPresentOrElse(compareAndConsume(entitySupplier, entityConsumer), () -> entityConsumer.accept(null));
    }

    private static <Entity> @NotNull Consumer<Entity> compareAndConsume(Supplier<Entity> entitySupplier, Consumer<Entity> entityConsumer) {
        return entity -> {
            if (!entity.equals(entitySupplier.get()))
                entityConsumer.accept(entity);
        };
    }
}
