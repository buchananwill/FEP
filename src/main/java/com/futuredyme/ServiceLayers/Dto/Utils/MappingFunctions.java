package com.futuredyme.ServiceLayers.Dto.Utils;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationDto;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MappingFunctions {

    /**
     * Aligns with the front end: entities with an ID equal to or greater than this offset are assumed un-persisted, and treated as such.
     * */
    public static final Long TRANSIENT_ID_OFFSET = (long) Math.pow(2, 50);

    public static GraphDto<OrganizationDto> getOrganizationDtoGraphDto(List<Organization> organization) {
        Function<Organization, OrganizationDto> dtoMapper = OrganizationDto::extract;
        GraphDtoBuilder<Organization, OrganizationRelationship, OrganizationDto> organizationGraphBuilder = new GraphDtoBuilder<>();
        return organizationGraphBuilder.getExhaustiveGraphDto(organization);
    }

    public static <T extends LongIdentifiable> List<Long> getIds(List<T> elementsWithLongIds) {
        return elementsWithLongIds.stream().map(LongIdentifiable::getId).distinct().toList();
    }

    @NotNull
    public static <T extends Identifiable<I>, I> Map<I, T> mapIdsToEntities(Collection<T> allById) {
        return allById.stream().collect(Collectors.toMap(
                T::getId,
                Function.identity()
        ));
    }

    @NotNull
    static <T extends LongIdentifiable> T getEntityNonNull(Map<Long, T> idToOrganizationMap, Long sourceOrTarget, Map<Long, T> newEntities) {
        return Optional.ofNullable(idToOrganizationMap.get(sourceOrTarget)).orElseGet(() ->
            newEntities.get(sourceOrTarget));
    }


}
