package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationshipRepository;
import com.futuredyme.Data.Generic.MetaData.Types.OrganizationTypeClosure;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.Party.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.OrganizationTypeClosureRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class OrganizationsService {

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


    @Transactional
    public GraphDto<OrganizationDto> putGraphDto(GraphDto<OrganizationDto> organizationGraphDto) {
        Map<Boolean, List<OrganizationDto>> partitionByIsNotTransient = organizationGraphDto.nodes().stream().map(DataNode::data).collect(Collectors.partitioningBy(dto -> dto.getId() < GraphFunctions.TRANSIENT_NODE_OFFSET));
        List<ClosureDto> closureDtos = organizationGraphDto.closureDtos().stream().filter(closure -> closure.getValue() == 1).toList();
        HashSet<ClosureDto> closureDtosSet = new HashSet<>(closureDtos);
        List<OrganizationDto> organizationDtos = partitionByIsNotTransient.get(true);
        List<Long> organizationIds = GraphFunctions.getIds(organizationDtos);
        Map<Long, OrganizationDto> alreadyExistingEntitiesIdMap = GraphFunctions.mapIdsToEntities(organizationDtos);
        List<Long> closureIds = GraphFunctions.getIds(closureDtos);
        List<Organization> alreadyExistingNodes = organizationRepository.findAllById(organizationIds);
        List<OrganizationRelationship> relationships = alreadyExistingNodes.stream().map(Organization::detachFromParents).flatMap(List::stream).toList();
        organizationRelationshipRepository.deleteAll(relationships);
        List<OrganizationDto> unPersistedNodes = partitionByIsNotTransient.get(false);
        List<Long> transientIds = GraphFunctions.getIds(unPersistedNodes);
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

        Map<Long, Organization> idToOrganizationMap = GraphFunctions.mapIdsToEntities(organizations);
        for (ClosureDto closureDto : closureDtos) {
            Long source = closureDto.getSource();
            Long target = closureDto.getTarget();
            Organization sourceNonNull = GraphFunctions.getEntityNonNull(idToOrganizationMap, source, transientIds, newOrganizations);
            Organization targetNonNull = GraphFunctions.getEntityNonNull(idToOrganizationMap, target, transientIds, newOrganizations);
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
        return GraphFunctions.getOrganizationDtoGraphDto(organizations);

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
