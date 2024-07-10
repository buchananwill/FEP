package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.ServiceLayers.Utils.Graph.GraphDtoBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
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
    public static <E extends SelfSerializing<E,D,I>, D extends DtoWrapper<E,D,I>, I> List<E> getEntityListFromDtoListPreserveOrder(List<D> dtoList, Function<Collection<I>, List<E>> idTo) {
        @NotNull Map<I, D> ids = mapIdsToEntities(dtoList);
        List<E> entityList = idTo.apply(ids.keySet());
        entityList.sort(Comparator.comparingInt(e -> dtoList.indexOf(ids.get(e.getId()))));
        return entityList;
    }

    public static <T,U> List<U> listToOtherList(List<T> tList, Function<T,U> convertToDto) {
        return tList.stream().map(convertToDto).toList();
    }
}
