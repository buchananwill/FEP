package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRelationshipRepository;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeClosureRepository;
import com.futuredyme.ServiceLayers.Services.Utils.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Services.Utils.GraphDtoUpdater;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class OrganizationsService implements BaseService<Organization, OrganizationDto, Long>, GraphService<Organization, OrganizationDto, OrganizationRelationship> {

    private final GraphDtoUpdater<Organization, OrganizationRelationship, OrganizationDto> graphDtoUpdater;

    private final OrganizationRepository organizationRepository;

    private final OrganizationTypeRepository organizationTypeRepository;

    @Override
    public GraphDto<OrganizationDto> getGraphByRootId(Long id) {
        return null;
    }

    private final OrganizationRelationshipRepository organizationRelationshipRepository;
    private final OrganizationTypeClosureRepository organizationTypeClosureRepository;

    public OrganizationsService(OrganizationRepository organizationRepository, OrganizationTypeRepository organizationTypeRepository, OrganizationRelationshipRepository organizationRelationshipRepository,
                                OrganizationTypeClosureRepository organizationTypeClosureRepository) {
        this.organizationRepository = organizationRepository;
        this.organizationTypeRepository = organizationTypeRepository;
        this.organizationRelationshipRepository = organizationRelationshipRepository;
        this.organizationTypeClosureRepository = organizationTypeClosureRepository;
        graphDtoUpdater = new GraphDtoUpdater<>(organizationRelationshipRepository, organizationRepository, this::createNewOrganizationsFromDtos, this::updateExistingOrganizationsFromDtos);
    }

    @Transactional
    public GraphDto<OrganizationDto> getGraphDto(Long organizationTypeId) {
        List<Organization> organization = organizationRepository.findByType_Id(organizationTypeId);
        return MappingFunctions.getOrganizationDtoGraphDto(organization);
    }
    @Transactional
    public GraphDto<OrganizationDto> getGraphDto(String organizationTypeName) {
        List<Organization> organization = organizationRepository.findByType_Name(organizationTypeName);
        return MappingFunctions.getOrganizationDtoGraphDto(organization);
    }
    @Transactional
    public GraphDto<OrganizationDto> getGraphDto() {
        List<Organization> organizations = organizationRepository.findAll();
        return MappingFunctions.getOrganizationDtoGraphDto(organizations);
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
                    organizationTypeMap.get(dto.getType().getId())
            );
            transientIdToEntityMap.put(dto.getId(), organization);

        });
        return transientIdToEntityMap;
    }



    @NotNull
    private static List<Long> getTypeIds(List<OrganizationDto> unPersistedNodes) {
        return unPersistedNodes.stream().map(OrganizationDto::getType).filter(Objects::nonNull).map(OrganizationTypeDto::getId).distinct().toList();
    }

    private List<Organization> updateExistingOrganizationsFromDtos(List<OrganizationDto> organizationDtoList) {
        Map<Long, OrganizationDto> alreadyExistingEntitiesIdMap = MappingFunctions.mapIdsToEntities(organizationDtoList);
        List<Organization> alreadyExistingNodes = organizationRepository.findAllById(new ArrayList<>(alreadyExistingEntitiesIdMap.keySet()));
//        List<OrganizationRelationship> relationships = alreadyExistingNodes.stream().map(Organization::detachFromParents).flatMap(List::stream).toList();
//        organizationRelationshipRepository.deleteAll(relationships);
        List<Long> typeIds = getTypeIds(organizationDtoList);
        Map<Long, OrganizationType> organizationTypeMap = organizationTypeRepository.findAllById(typeIds).stream().collect(Collectors.toMap(
                OrganizationType::getId,
                Function.identity()
        ));

        for (Organization alreadyExistingNode : alreadyExistingNodes) {
            Long id = alreadyExistingNode.getId();
            OrganizationDto organizationDto = alreadyExistingEntitiesIdMap.get(id);
            alreadyExistingNode.setName(organizationDto.getName());
            OrganizationTypeDto type = organizationDto.getType();
            if (type != null){
                Long id1 = type.getId();
                if (!alreadyExistingNode.getType().getId().equals(id1)) {
                OrganizationType organizationType = organizationTypeMap.get(id1);
                alreadyExistingNode.setType(organizationType);
            }
            }
        }
        return alreadyExistingNodes;
    }


    @Transactional
    @Override
    public GraphDto<OrganizationDto> getGraph() {
        return getGraphDto();
    }

    public GraphDto<OrganizationDto> putGraphDto(GraphDtoPutRequestBody<OrganizationDto> graphDtoPutRequestBody) throws CircularHierarchyException {
        return graphDtoUpdater.putGraphDto(graphDtoPutRequestBody);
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
            closureStream = ncwGraphDtoBuilder.getClosureStream(organizationType, depth.get(), depthOp);
        }
        return closureStream.map(OrganizationTypeClosure::getChild).map(OrganizationTypeDto::extract).toList();
    }

    @Override
    public OrganizationDto getDtoById(Long id) {
        return null;
    }

    @Override
    public OrganizationDto createEntity(OrganizationDto entityDto) {
        return null;
    }

    @Override
    public OrganizationDto updateEntity(Long id, OrganizationDto organizationDto) {
        return null;
    }

    @Override
    public void deleteEntity(Long id) {

    }

    @Override
    public Page<OrganizationDto> getDtoPage(Pageable pageable) {
        return null;
    }

    @Override
    public List<OrganizationDto> getDtoList() {
        return null;
    }
}
