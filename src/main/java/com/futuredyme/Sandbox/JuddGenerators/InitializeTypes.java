package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Dto.Generic.Types.*;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Party.Graph.PartyNodeRelationshipType;
import com.futuredyme.Entities.Party.Graph.PartyNodeRelationshipTypeRepository;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;


@Component
@Profile("init-judd")
public class InitializeTypes {

    private static final Logger logger = LoggerFactory.getLogger(InitializeTypes.class);
    public static final String CLASS_BLOCK = "Class Block";
    public static final String SECONDARY_SCHOOL = "Secondary School";

    private final OrganizationTypeService organizationTypeService;


    // Party Types
    private  final OrganizationTypeDto DIVISION_DTO = OrganizationTypeDto.builder().name(PartyAndRoleTypes.ORGANISATION_DIVISION_GROUP_TYPE_NAME).build(); //();
    private  final OrganizationTypeDto DEPARTMENT_DTO = OrganizationTypeDto.builder().name(PartyAndRoleTypes.DEPARTMENT_TYPE_NAME).build();
    private  final OrganizationTypeDto STUDENT_GROUP_DTO = OrganizationTypeDto.builder().name(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME).build();
    private  final OrganizationTypeDto YEAR_GROUP_DTO = OrganizationTypeDto.builder().name(PartyAndRoleTypes.YEAR_GROUP_TYPE_NAME).build();
    private  final OrganizationTypeDto YEAR_GROUP_COHORT_DTO = OrganizationTypeDto.builder().name(PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME).build();
    private  final OrganizationTypeDto CLASS_BLOCK_DTO = OrganizationTypeDto.builder().name(CLASS_BLOCK).build();
    private  final OrganizationTypeDto SECONDARY_SCHOOL_DTO = OrganizationTypeDto.builder().name(SECONDARY_SCHOOL).build();
    private final List<OrganizationTypeDto> orgTypesList = List.of(
            DIVISION_DTO,
            DEPARTMENT_DTO,
            STUDENT_GROUP_DTO,
            YEAR_GROUP_DTO,
            YEAR_GROUP_COHORT_DTO,
            CLASS_BLOCK_DTO,
            SECONDARY_SCHOOL_DTO
    );

    // Role Types

    private final UserRoleTypeDto STUDENT_USER_ROLE_TYPE = UserRoleTypeDto.builder().name(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME).build();
    private final AssetRoleTypeDto CLASSROOM_ROLE_TYPE = AssetRoleTypeDto.builder().name(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME).build();
    private final ProviderRoleTypeDto TEACHER_ROLE_TYPE = ProviderRoleTypeDto.builder().name(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME).build();
    private final ProviderRoleTypeDto ASSISTANT_ROLE_TYPE = ProviderRoleTypeDto.builder().name(PartyAndRoleTypes.ASSISTANT).build();
    private final ProviderRoleTypeDto TECHNICIAN_ROLE_TYPE = ProviderRoleTypeDto.builder().name(PartyAndRoleTypes.TECHNICIAN).build();
    private final ProviderRoleTypeDto FACULTY_ROLE_TYPE = ProviderRoleTypeDto.builder().name(PartyAndRoleTypes.FACULTY_GROUP_NAME).build();



    // Relationship Types
    private final PartyNodeRelationshipTypeDto MEMBERSHIP = PartyNodeRelationshipTypeDto.builder().name(PartyAndRoleTypes.MEMBERSHIP_RELATIONSHIP_TYPE_NAME).build();
    private final PartyNodeRelationshipTypeDto YEAR_GROUP_MEMBERSHIP = PartyNodeRelationshipTypeDto.builder().name(PartyAndRoleTypes.YEAR_GROUP_MEMBERSHIP_TYPE_NAME).build();

    // Asset Type

    private final AssetTypeDto PREMISES = AssetTypeDto.builder().name(AssetTypes.PREMISES_ASSET_TYPE_NAME).isMoveable(false).build();
    private final AssetTypeDto LEARNING_SPACE = AssetTypeDto.builder().name(AssetTypes.LEARNING_SPACE_ASSET_TYPE_NAME).isMoveable(false).build();
    private final AssetTypeDto CLASS_ROOM = AssetTypeDto.builder().name(AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME).isMoveable(false).build();
    private final AssetTypeDto BUILDING = AssetTypeDto.builder().name(AssetTypes.BUILDING_ASSET_TYPE_NAME).isMoveable(false).build();
    private final AssetTypeDto FLOOR = AssetTypeDto.builder().name(AssetTypes.FLOOR_OF_BUILDING_ASSET_TYPE_NAME).isMoveable(false).build();
    private final AssetTypeDto CAMPUS = AssetTypeDto.builder().name(AssetTypes.CAMPUS_ASSET_TYPE_NAME).isMoveable(false).build();
    private final List<AssetTypeDto> assetTypeDtos = List.of(PREMISES, LEARNING_SPACE, CLASS_ROOM, BUILDING, FLOOR, CAMPUS);
    private final AssetTypeService assetTypeService;
    private final PartyNodeRelationshipTypeRepository partyNodeRelationshipTypeRepository;
    private final OrganizationTypeRepository organizationTypeRepository;
    private final UserRoleTypeService userRoleTypeService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final ProviderRoleTypeService providerRoleTypeService;


    public InitializeTypes(OrganizationTypeService organizationTypeService, AssetTypeService assetTypeService,
                           PartyNodeRelationshipTypeRepository partyNodeRelationshipTypeRepository,
                           OrganizationTypeRepository organizationTypeRepository, UserRoleTypeService userRoleTypeService, AssetRoleTypeService assetRoleTypeService, ProviderRoleTypeService providerRoleTypeService) {
        this.organizationTypeService = organizationTypeService;
        this.assetTypeService = assetTypeService;
        this.partyNodeRelationshipTypeRepository = partyNodeRelationshipTypeRepository;
        this.organizationTypeRepository = organizationTypeRepository;
        this.userRoleTypeService = userRoleTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.providerRoleTypeService = providerRoleTypeService;
    }



    @Transactional
    public void run() {
        Transaction tx = null;

        Map<OrganizationTypeDto, OrganizationType> organizationTypeDtoMap = orgTypesList.stream().collect(Collectors.toMap(
                Function.identity(),
                organizationTypeService::getOrCreateEntity
        ));

        Map<AssetTypeDto, AssetType> assetTypeDtoAssetTypeMap = assetTypeDtos.stream().collect(
                Collectors.toMap(
                        Function.identity(),
                        assetTypeService::getOrCreateEntity
                )
        );

        BiConsumer<AssetTypeDto, AssetTypeDto> attachAssetTypeChildToParent = getAttachChildToParentFunction(assetTypeDtoAssetTypeMap);
        
        attachAssetTypeChildToParent.accept(BUILDING, PREMISES);
        attachAssetTypeChildToParent.accept(FLOOR, PREMISES);
        attachAssetTypeChildToParent.accept(LEARNING_SPACE, PREMISES);
        attachAssetTypeChildToParent.accept(CAMPUS, PREMISES);
        attachAssetTypeChildToParent.accept(CLASS_ROOM, LEARNING_SPACE);

        BiConsumer<OrganizationTypeDto, OrganizationTypeDto> attachOrgTypeToParent = getAttachChildToParentFunction(organizationTypeDtoMap);
        
        attachOrgTypeToParent.accept(YEAR_GROUP_DTO, STUDENT_GROUP_DTO);
        attachOrgTypeToParent.accept(YEAR_GROUP_COHORT_DTO, STUDENT_GROUP_DTO);
        attachOrgTypeToParent.accept(CLASS_BLOCK_DTO, STUDENT_GROUP_DTO);

        OrganizationType type = organizationTypeDtoMap.get(CLASS_BLOCK_DTO);

        userRoleTypeService.createEntity(STUDENT_USER_ROLE_TYPE);
        assetRoleTypeService.createEntity(CLASSROOM_ROLE_TYPE);
        providerRoleTypeService.createEntity(FACULTY_ROLE_TYPE);
        providerRoleTypeService.createEntity(TEACHER_ROLE_TYPE);
        providerRoleTypeService.createEntity(TECHNICIAN_ROLE_TYPE);
        providerRoleTypeService.createEntity(ASSISTANT_ROLE_TYPE);

        List<OrganizationType> yearBlockTypeList = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            String yearBlockTypeName = String.format("Year %s", i + 7);
            OrganizationType organizationType = new OrganizationType(yearBlockTypeName, type);
            yearBlockTypeList.add(organizationType);
        }
        organizationTypeRepository.saveAll(yearBlockTypeList);

        PartyNodeRelationshipType membership = partyNodeRelationshipTypeRepository.save(new PartyNodeRelationshipType(MEMBERSHIP.getName()));
        PartyNodeRelationshipType yearGroupMembership = partyNodeRelationshipTypeRepository.save(new PartyNodeRelationshipType(YEAR_GROUP_MEMBERSHIP.getName()));
        yearGroupMembership.setParentType(membership);

    }
    
    private static <T extends ClosureNode<T,?>, DtoOfT> BiConsumer<DtoOfT, DtoOfT> getAttachChildToParentFunction(Map<DtoOfT, T> map) {
        return (DtoOfT child, DtoOfT parent) -> {
            T t = map.get(parent);
            map.get(child).getClosureManager().attachToParent(t);
        };
    } 



}
