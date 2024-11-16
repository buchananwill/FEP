package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRolePostRequestHandler;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesBatchService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRolePostRequestHandler;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;

import java.util.Arrays;

public enum InitDataTypeEnum {

    WORK_SCHEMA_NODE(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeService.class, // Service class
                    WorkSchemaNodeService::postManualDefinitions // Service method
            )
    ),

    KNOWLEDGE_DOMAIN(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    KnowledgeDomainService.class,
                    KnowledgeDomainService::postWithKnowledgeDomainWithParentAndRgbDto
            )
    ),

    ASSET_TYPE(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    AssetTypeGraphService.class,
                    AssetTypeGraphService::postNestedEntityTree
            )
    ),

    ORGANIZATION_TYPE_LIST(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    OrganizationTypeGraphService.class,
                    OrganizationTypeGraphService::postNestedEntityTreeList
            )
    ),

    USER_ROLE_TYPE_LIST(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    UserRoleTypeGraphService.class,
                    UserRoleTypeGraphService::postNestedEntityTreeList
            )
    ),
    ASSET_ROLE_TYPE_LIST(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    AssetRoleTypeGraphService.class,
                    AssetRoleTypeGraphService::postNestedEntityTreeList
            )
    ),

    PROVIDER_ROLE_TYPE_LIST(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    ProviderRoleTypeGraphService.class,
                    ProviderRoleTypeGraphService::postNestedEntityTreeList
            )
    ),

    CYCLE_DEFINITION(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    CycleService.class,
                    CycleService::createFromCycleSubspanDefinitions
            )
    ),

    WORK_TASK_TYPE_NAME_STRINGS(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    WorkTaskTypeService.class,
                    WorkTaskTypeService::findOrCreateNames
            )
    ),

    KNOWLEDGE_LEVEL_SERIES_LIST(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    KnowledgeLevelSeriesBatchService.class,
                    KnowledgeLevelSeriesBatchService::createSaveAndFlushEntitiesFromDtoList
            )
    ),

    RESOURCE_REQUIREMENT_SUMMARY_LIST(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    WorkTaskTypeService.class,
                    WorkTaskTypeService::createWithResourceRequirementItemSummaries
            )
    ),

    ORGANIZATION_WORK_HIERARCHY(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    OrganizationService.class,
                    OrganizationService::postOrganizationWorkHierarchy
            )
    ),

    AUTO_CAROUSEL_OPTIONS(
            new InitDataContext<>(
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeService.class,
                    WorkSchemaNodeService::postAutoCarouselGroupOptions
            )
    ),

    CAROUSEL_ORDERS(
            new InitDataContext<>(
                    () -> new TypeReference<>() {
                    },
                    CarouselOrderService.class,
                    CarouselOrderService::postCarouselOrdersForNewUsers
            )
    ),

    PROVIDER_ROLES(
            new InitDataContext<>(
            () -> new TypeReference<>() {
            },
            ProviderRolePostRequestHandler.class,
            ProviderRolePostRequestHandler::handleBatchPostRequest
    )),

    ASSET_ROLES(
            new InitDataContext<>(
                    () -> new TypeReference<>() {
                    },
                    AssetRolePostRequestHandler.class,
                    AssetRolePostRequestHandler::handleBatchPostRequest
            )
    )
    ;




    private final InitDataContext<?, ?> handler;

    InitDataTypeEnum(InitDataContext<?, ?> initDataContext) {
        this.handler = initDataContext;
    }

    public static InitDataTypeEnum fromName(String name) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown init data type: " + name));
    }

    public InitDataContext<?, ?> getContext() {
        return handler;
    }
}
