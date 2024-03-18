package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationshipRepository;
import com.futuredyme.Data.Generic.MetaData.Types.OrganizationTypeClosure;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.Party.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeClosureRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.*;
import com.futuredyme.ServiceLayers.Services.Processing.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Services.Processing.GraphDtoSaver;
import com.futuredyme.ServiceLayers.Services.Processing.GraphFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class OrganizationsService {

    private final GraphDtoSaver<Organization, OrganizationRelationship, OrganizationDto> graphDtoSaver;

    private final OrganizationRepository organizationRepository;

    private final OrganizationTypeRepository organizationTypeRepository;

    private final OrganizationRelationshipRepository organizationRelationshipRepository;
    private final OrganizationTypeClosureRepository organizationTypeClosureRepository;

    public OrganizationsService(OrganizationRepository organizationRepository, OrganizationTypeRepository organizationTypeRepository, OrganizationRelationshipRepository organizationRelationshipRepository,
                                OrganizationTypeClosureRepository organizationTypeClosureRepository) {
        this.organizationRepository = organizationRepository;
        this.organizationTypeRepository = organizationTypeRepository;
        this.organizationRelationshipRepository = organizationRelationshipRepository;
        this.organizationTypeClosureRepository = organizationTypeClosureRepository;
        graphDtoSaver = new GraphDtoSaver<>(organizationRelationshipRepository, organizationRepository, this::createNewOrganizationsFromDtos, this::updateExistingOrganizationsFromDtos);
    }

    @Transactional
    public GraphDto<OrganizationDto> getGraphDto(Long organizationTypeId) {
        List<Organization> organization = organizationRepository.findByOrganizationType_Id(organizationTypeId);
        return GraphFunctions.getOrganizationDtoGraphDto(organization);
    }
    @Transactional
    public GraphDto<OrganizationDto> getGraphDto(String organizationTypeName) {
        List<Organization> organization = organizationRepository.findByOrganizationType_Name(organizationTypeName);
        return GraphFunctions.getOrganizationDtoGraphDto(organization);
    }
    @Transactional
    public GraphDto<OrganizationDto> getGraphDto() {
        List<Organization> organizations = organizationRepository.findAll();
        return GraphFunctions.getOrganizationDtoGraphDto(organizations);
    }

    private Map<Long, Organization> createNewOrganizationsFromDtos(List<OrganizationDto> unPersistedNodes) {
        List<Long> typeIds = getTypeIds(unPersistedNodes);
        Map<Long, OrganizationType> organizationTypeMap = organizationTypeRepository.findAllById(typeIds).stream().collect(Collectors.toMap(
                OrganizationType::getId,
                Function.identity()
        ));
        Map<Long, Organization> transientIdToEntityMap = new HashMap<>();
        unPersistedNodes.forEach(dto -> {
            Organization organization = new Organization(
                    dto.getName(),
                    organizationTypeMap.get(dto.getOrganizationType().getId())
            );
            transientIdToEntityMap.put(dto.getId(), organization);

        });
        return transientIdToEntityMap;
    }

    @NotNull
    private static List<Long> getTypeIds(List<OrganizationDto> unPersistedNodes) {
        return unPersistedNodes.stream().map(OrganizationDto::getOrganizationType).map(OrganizationTypeDto::getId).distinct().toList();
    }

    private List<Organization> updateExistingOrganizationsFromDtos(List<OrganizationDto> organizationDtoList) {
        Map<Long, OrganizationDto> alreadyExistingEntitiesIdMap = GraphFunctions.mapIdsToEntities(organizationDtoList);
        List<Organization> alreadyExistingNodes = organizationRepository.findAllById(new ArrayList<>(alreadyExistingEntitiesIdMap.keySet()));
        List<OrganizationRelationship> relationships = alreadyExistingNodes.stream().map(Organization::detachFromParents).flatMap(List::stream).toList();
        organizationRelationshipRepository.deleteAll(relationships);
        List<Long> typeIds = getTypeIds(organizationDtoList);
        Map<Long, OrganizationType> organizationTypeMap = organizationTypeRepository.findAllById(typeIds).stream().collect(Collectors.toMap(
                OrganizationType::getId,
                Function.identity()
        ));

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
        return alreadyExistingNodes;
    }


    @Transactional
    public GraphDto<OrganizationDto> putGraphDto(GraphDtoPutRequestBody<OrganizationDto> graphDtoPutRequestBody) {
        GraphDto<OrganizationDto> graphDto = graphDtoPutRequestBody.getGraphDto();
        List<Long> deletedClosureIdList = graphDtoPutRequestBody.getDeletedClosureIdList();
        List<Long> deletedNodeIdList = graphDtoPutRequestBody.getDeletedNodeIdList();
        deleteNodes(deletedNodeIdList);
        deleteClosures(deletedClosureIdList);
        return graphDtoSaver.putGraphDto(graphDto);
    }

    @Transactional
    public void deleteNodes(List<Long> nodeIds) {
        organizationRepository.deleteAllById(nodeIds);
    }

    @Transactional
    public void deleteClosures(List<Long> linkIds) {
        organizationRelationshipRepository.deleteAllById(linkIds);
    }



    @Transactional
    public List<OrganizationTypeDto> getTypesWithDepthCondition(Long parentTypeId, Optional<Integer> depth, String depthOp) {
        Optional<OrganizationType> byId = organizationTypeRepository.findById(parentTypeId);
        if (byId.isEmpty()) return new ArrayList<>();
        OrganizationType organizationType = byId.get();
        Stream<OrganizationTypeClosure> closureStream;
        GraphDtoBuilder<OrganizationType, OrganizationTypeClosure, OrganizationTypeDto> ncwGraphDtoBuilder = new GraphDtoBuilder<>();
        if (depth.isEmpty()) {
            closureStream = organizationType.getClosuresAsParent().stream();
        } else {
            closureStream = ncwGraphDtoBuilder.getTypeClosureList(organizationType, depth.get(), depthOp);
        }
        return closureStream.map(OrganizationTypeClosure::getChild).map(OrganizationTypeDto::extract).toList();
    }

}
