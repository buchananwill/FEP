package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationshipRepository;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.Party.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GraphService {

    public static final Long TRANSIENT_NODE_OFFSET = (long) Math.pow(2, 50);

    private final OrganizationRepository organizationRepository;

    private final OrganizationTypeRepository organizationTypeRepository;

    private final OrganizationRelationshipRepository organizationRelationshipRepository;

    public GraphService(OrganizationRepository organizationRepository, OrganizationTypeRepository organizationTypeRepository, OrganizationRelationshipRepository organizationRelationshipRepository) {
        this.organizationRepository = organizationRepository;
        this.organizationTypeRepository = organizationTypeRepository;
        this.organizationRelationshipRepository = organizationRelationshipRepository;
    }

    @Transactional
    public GraphDto<OrganizationDto> getGraphDto() {
        Organization organization = organizationRepository.findByName("All Classes").orElseThrow(NoSuchElementException::new);
        return getOrganizationDtoGraphDto(organization);
    }

    private static GraphDto<OrganizationDto> getOrganizationDtoGraphDto(Organization organization) {
        Function<Organization, OrganizationDto> dtoMapper = OrganizationDto::extract;
        GraphDtoBuilder<Organization, OrganizationRelationship, OrganizationDto> organizationGraphBuilder = new GraphDtoBuilder<>();
        return organizationGraphBuilder.getGraphDto(organization, dtoMapper);
    }

    @Transactional
    public GraphDto<OrganizationDto> putGraphDto(GraphDto<OrganizationDto> organizationGraphDto) {
        Map<Boolean, List<OrganizationDto>> partitionByIsNotTransient = organizationGraphDto.nodes().stream().map(DataNode::data).collect(Collectors.partitioningBy(dto -> dto.getId() < TRANSIENT_NODE_OFFSET));
        List<ClosureDto> closureDtos = organizationGraphDto.closureDtos().stream().filter(closure -> closure.getValue() == 1).toList();
        HashSet<ClosureDto> closureDtosSet = new HashSet<>(closureDtos);
        List<OrganizationDto> organizationDtos = partitionByIsNotTransient.get(true);
        List<Long> organizationIds = getIds(organizationDtos);
        Map<Long, OrganizationDto> alreadyExistingEntitiesIdMap = mapIdsToEntities(organizationDtos);
        List<Long> closureIds = getIds(closureDtos);
        List<Organization> alreadyExistingNodes = organizationRepository.findAllById(organizationIds);
        List<OrganizationRelationship> relationships = alreadyExistingNodes.stream().map(Organization::detachFromParents).flatMap(List::stream).toList();
        organizationRelationshipRepository.deleteAll(relationships);
        List<OrganizationDto> unPersistedNodes = partitionByIsNotTransient.get(false);
        List<Long> transientIds = getIds(unPersistedNodes);
        List<Long> typeIds = unPersistedNodes.stream().map(OrganizationDto::getOrganizationType).map(OrganizationTypeDto::getId).distinct().toList();
        Map<Long, OrganizationType> organizationTypeMap = organizationTypeRepository.findAllById(typeIds).stream().collect(Collectors.toMap(
                OrganizationType::getId,
                Function.identity()
        ));

        List<Organization> newOrganizations = unPersistedNodes.stream().map(dto -> new Organization(
                dto.getName(),
                organizationTypeMap.get(dto.getOrganizationType().getId())
        )).toList();
        organizationRepository.saveAll(newOrganizations);
        List<Organization> organizations = new ArrayList<>(alreadyExistingNodes);
        organizations.addAll(newOrganizations);

        Map<Long, Organization> idToOrganizationMap = mapIdsToEntities(organizations);
        for (ClosureDto closureDto : closureDtos) {
            Long source = closureDto.getSource();
            Long target = closureDto.getTarget();
            Organization sourceNonNull = getEntityNonNull(idToOrganizationMap, source, transientIds, newOrganizations);
            Organization targetNonNull = getEntityNonNull(idToOrganizationMap, target, transientIds, newOrganizations);
            sourceNonNull.attachToParent(targetNonNull);
                closureDtosSet.remove(closureDto);
            }

        for (Organization alreadyExistingNode : alreadyExistingNodes) {
            Long id = alreadyExistingNode.getId();
            OrganizationDto organizationDto = alreadyExistingEntitiesIdMap.get(id);
            alreadyExistingNode.setName(organizationDto.getName());
            Long typeId = organizationDto.getOrganizationType().getId();
            if (!alreadyExistingNode.getOrganizationType().getId().equals(typeId)) {
                OrganizationType organizationType = organizationTypeMap.get(typeId);
                alreadyExistingNode.setOrganizationType(organizationType);
            }
        }

        organizationRepository.saveAllAndFlush(organizations);
        Organization organizationRoot = organizations.stream().sorted(Comparator.comparingInt(n -> n.getClosuresAsChild().size())).toList().get(0);
        return getOrganizationDtoGraphDto(organizationRoot);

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
    private static <T extends LongIdentifiable> T getEntityNonNull(Map<Long, T> idToOrganizationMap, Long source, List<Long> transientIds, List<T> newEntities) {
        return Optional.ofNullable(idToOrganizationMap.get(source)).orElseGet(() -> {
            int unsavedNodeIndex = transientIds.indexOf(source);
            return newEntities.get(unsavedNodeIndex);
        });
    }

    @Transactional
    public void deleteNodes(List<Long> nodeIds) {
//        organizationRelationshipRepository.deleteAll(organizationRelationshipRepository.findByParent_IdInOrChild_IdIn(nodeIds, nodeIds));
        organizationRepository.deleteAllById(nodeIds);
    }

    @Transactional
    public void deleteLinks(List<Long> linkIds) {
        organizationRelationshipRepository.deleteAllById(linkIds);
    }
}
