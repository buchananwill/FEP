package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.Types.OrganizationTypeClosure;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationDto;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GraphFunctions {
    public static final Long TRANSIENT_NODE_OFFSET = (long) Math.pow(2, 50);

    static GraphDto<OrganizationDto> getOrganizationDtoGraphDto(List<Organization> organization) {
        Function<Organization, OrganizationDto> dtoMapper = OrganizationDto::extract;
        GraphDtoBuilder<Organization, OrganizationRelationship, OrganizationDto> organizationGraphBuilder = new GraphDtoBuilder<>();
        return organizationGraphBuilder.getGraphDto(organization, dtoMapper);
    }

    public static <T extends LongIdentifiable> List<Long> getIds(List<T> elementsWithLongIds) {
        return elementsWithLongIds.stream().map(LongIdentifiable::getId).distinct().toList();
    }

    @NotNull
    public static <T extends Identifiable<I>, I> Map<I, T> mapIdsToEntities(List<T> allById) {
        return allById.stream().collect(Collectors.toMap(
                T::getId,
                Function.identity()
        ));
    }

    @NotNull
    static <T extends LongIdentifiable> T getEntityNonNull(Map<Long, T> idToOrganizationMap, Long source, List<Long> transientIds, List<T> newEntities) {
        return Optional.ofNullable(idToOrganizationMap.get(source)).orElseGet(() -> {
            int unsavedNodeIndex = transientIds.indexOf(source);
            return newEntities.get(unsavedNodeIndex);
        });
    }


}
