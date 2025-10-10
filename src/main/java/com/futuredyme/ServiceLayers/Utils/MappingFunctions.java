package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Dto.HasParentNameStringList;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.ServiceLayers.Utils.Graph.GraphDtoBuilder;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class MappingFunctions {

    /**
     * Aligns with the front end: entities with an ID equal to or greater than this offset are assumed un-persisted, and treated as such.
     * */
    public static final Long TRANSIENT_ID_OFFSET = (long) Math.pow(2, 50);

    public static GraphDto<OrganizationDto> getOrganizationDtoGraphDto(List<Organization> organization) {
        GraphDtoBuilder<Organization, OrganizationRelationship, OrganizationDto> organizationGraphBuilder = new GraphDtoBuilder<>();
        return organizationGraphBuilder.getExhaustiveGraphDto(organization);
    }

    public static <T extends Identifiable<U>, U> List<U> getIds(List<T> elementsWithLongIds) {
        return elementsWithLongIds.stream().map(Identifiable::getId).distinct().toList();
    }

    @NotNull
    public static <T extends Identifiable<I>, I> Map<I, T> mapIdsToEntities(Collection<T> allById) {
        return allById.stream().collect(Collectors.toMap(
                T::getId,
                Function.identity()
        ));
    }


    @NotNull
    public static <A, B, C> Map<A, B> joinMapsOnCommonKey(Map<C, A> mapCtoA, Map<C, B> mapCtoB) {
        Map<A, B> layerToListMap = new HashMap<>();
        for (C layerIdClass : mapCtoB.keySet()) {
            B ws = mapCtoB.get(layerIdClass);
            A layer = mapCtoA.get(layerIdClass);
            if (layer == null || ws == null) throw new IllegalArgumentException(String.format("Null matching: %s, %s", layer, ws));
            layerToListMap.put(layer, ws);
        }
        return layerToListMap;
    }

    @NotNull
    public static <A, B, C> Map<A, C> joinMapsOnValueGoesToKey(Map<A, B> mapAtoB, Map<B, C> mapBtoC) {
        Map<A, C> layerToListMap = new HashMap<>();
        for (Map.Entry<A, B> entryOuter : mapAtoB.entrySet()) {
            B middleKey = entryOuter.getValue();
            A outerKey = entryOuter.getKey();
            C innerValue = mapBtoC.get(middleKey);
            layerToListMap.put(outerKey, innerValue);
        }
        return layerToListMap;
    }

    @NotNull
    public static <E extends SelfSerializing<E,D,I>, D extends DtoWrapper<E,D,I>, I> List<E> getEntityListFromDtoListPreserveOrder(List<D> dtoList, Function<Collection<I>, List<E>> idTo) {
        @NotNull Map<I, D> ids = mapIdsToEntities(dtoList);
        List<E> entityList = idTo.apply(ids.keySet());
        entityList.sort(Comparator.comparingInt(e -> dtoList.indexOf(ids.get(e.getId()))));
        return entityList;
    }

    public static <T,U> List<U> listToOtherList(List<T> tList, Function<T,U> convertToDto) {
        return tList.stream().map(convertToDto).collect(Collectors.toCollection(ArrayList::new));
    }

    public static <K, V1, V2> Map<K,V2> replaceValuesKeepKeys(Map<K,V1> originalMap, Function<V1, V2> valueMapper) {
        return originalMap.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> valueMapper.apply(entry.getValue())
                ));
    }

    public static <K1, K2, V> Map<K2, V> replaceKeysKeepValues(Map<K1, V> originalMap, Function<K1, K2> keyMapper) {
        return originalMap.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        entry -> keyMapper.apply(entry.getKey()),
                        Map.Entry::getValue
                ));
    }

    private static <T, U, V> @NotNull Map<T, Set<V>> reMapListToSet(Map<T, List<U>> collect, Function<U, V> reMapper) {
        return collect.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(reMapper)
                                .collect(Collectors.toSet())
                ));
    }

    private static <T, U> Map<Set<U>, Set<T>> pivotMatchingSets(Map<T, Set<U>> tSetMap) {
        Map<Set<U>, Set<T>> setUsetTMap = new HashMap<>();
        for (Map.Entry<T, Set<U>> tSetEntry : tSetMap.entrySet()) {
            setUsetTMap.computeIfAbsent(tSetEntry.getValue(), k -> new HashSet<>()).add(tSetEntry.getKey());
        }
        return setUsetTMap;
    }

    public static <T,U,V,W, C extends Collection<V>> @NotNull Map<T, Map<U, C>> reverseInnerMapAndMergeToCollection(Map<T, Map<W, U>> tMapMap, Supplier<C> collectionSupplier, Function<W,V> wvFunction) {
        return tMapMap
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().entrySet().stream()
                                .collect(Collectors.toMap(
                                        Map.Entry::getValue,
                                        e -> {
                                            C vCollection = collectionSupplier.get();
                                            vCollection.add(wvFunction.apply(e.getKey()));
                                            return vCollection;
                                        },
                                        (set1, set2) -> {
                                            set1.addAll(set2);
                                            return set1;
                                        }
                                ))
                ));
    }

    public static <T, U, V> Map<Map<U, V>, Set<T>> pivotMatchingMaps(Map<T, Map<U, V>> tMapMap) {
        Map<Map<U, V>, Set<T>> setUsetTMap = new HashMap<>();
        for (Map.Entry<T, Map<U, V>> tMapEntry : tMapMap.entrySet()) {
            setUsetTMap.computeIfAbsent(tMapEntry.getValue(), k -> new HashSet<>()).add(tMapEntry.getKey());
        }
        return setUsetTMap;
    }

    public static <DtoField, EntityField> void updateFromDtoWithFallback(Supplier<DtoField> tSupplier, Function<DtoField, EntityField> transformer, Consumer<EntityField> tConsumer, EntityField fallback) {
        Optional.ofNullable(tSupplier.get()).map(transformer).ifPresentOrElse(tConsumer, () -> tConsumer.accept(fallback));
    }

    public static <T extends HasName> @NotNull Map<String, T> getNameToEntityMap(List<T> byNameIn) {
        return byNameIn.stream().collect(Collectors.toMap(
                T::getName,
                Function.identity()
        ));
    }

    public static List<String> parseCsvToStringList(@Nullable String csv) {
        if (csv == null) return List.of();
        return Arrays.stream(csv.split(",")).map(String::trim).toList();
    }

    public static <T extends HasParentNameStringList> @NotNull Map<T, Set<T>> getChildToParentSetsMap(List<T> tList) {
        Map<String, T> nameToDtoMap = getNameToEntityMap(tList);
        return tList.stream().collect(Collectors.toMap(
                Function.identity(),
                t -> t.getParentNamesList().stream().map(nameToDtoMap::get).filter(Objects::nonNull).collect(Collectors.toSet())
        ));
    }

    public static int nullToNegativeOne(Integer nullableInteger) {
        return nullableInteger == null ? -1 : nullableInteger;
    }

    public static <T> T getLastInList(List<T> list) {
        return list.get(list.size() - 1);
    }

    public static <C extends Closure<?, C>> boolean isNotRecursive(C closure){
        return !closure.getChild().getId().equals(closure.getParent().getId());
    }
}
