package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRolePostRequestHandler;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesBatchService;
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
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeService.class, // Service class
                    WorkSchemaNodeService::postManualDefinitions // Service method
            )
    ),

    KNOWLEDGE_DOMAIN(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    KnowledgeDomainService.class,
                    KnowledgeDomainService::postWithKnowledgeDomainWithParentAndRgbDto
            )
    ),

    ASSET_TYPE(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    AssetTypeGraphService.class,
                    AssetTypeGraphService::postNestedEntityTree
            )
    ),

    ORGANIZATION_TYPE_LIST(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    OrganizationTypeGraphService.class,
                    OrganizationTypeGraphService::postNestedEntityTreeList
            )
    ),

    USER_ROLE_TYPE_LIST(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    UserRoleTypeGraphService.class,
                    UserRoleTypeGraphService::postNestedEntityTreeList
            )
    ),
    ASSET_ROLE_TYPE_LIST(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    AssetRoleTypeGraphService.class,
                    AssetRoleTypeGraphService::postNestedEntityTreeList
            )
    ),

    PROVIDER_ROLE_TYPE_LIST(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    ProviderRoleTypeGraphService.class,
                    ProviderRoleTypeGraphService::postNestedEntityTreeList
            )
    ),

    CYCLE_DEFINITION(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    CycleService.class,
                    CycleService::createFromCycleSubspanDefinitions
            )
    ),

    WORK_TASK_TYPE_NAME_STRINGS(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    WorkTaskTypeService.class,
                    WorkTaskTypeService::findOrCreateNames
            )
    ),

    KNOWLEDGE_LEVEL_SERIES_LIST(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    KnowledgeLevelSeriesBatchService.class,
                    KnowledgeLevelSeriesBatchService::createSaveAndFlushEntitiesFromDtoList
            )
    ),

    RESOURCE_REQUIREMENT_SUMMARY_LIST(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    WorkTaskTypeService.class,
                    WorkTaskTypeService::createWithResourceRequirementItemSummaries
            )
    ),

    ORGANIZATION_WORK_HIERARCHY(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    OrganizationService.class,
                    OrganizationService::postOrganizationWorkHierarchy
            )
    ),

    AUTO_CAROUSEL_OPTIONS(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeService.class,
                    WorkSchemaNodeService::postAutoCarouselGroupOptions
            )
    ),

    CAROUSEL_ORDERS(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    CarouselOrderService.class,
                    CarouselOrderService::postCarouselOrdersForNewUsers
            )
    ),

    PROVIDER_ROLES(
            new DataProcessingContext<>(
            () -> new TypeReference<>() {
            },
            ProviderRolePostRequestHandler.class,
            ProviderRolePostRequestHandler::handleBatchPostRequest
    )),

    ASSET_ROLES(
            new DataProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    AssetRolePostRequestHandler.class,
                    AssetRolePostRequestHandler::handleBatchPostRequest
            )
    )
    ;




    private final DataProcessingContext<?, ?> handler;

    InitDataTypeEnum(DataProcessingContext<?, ?> dataProcessingContext) {
        this.handler = dataProcessingContext;
    }

    public static InitDataTypeEnum fromName(String name) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown init data type: " + name));
    }

    public DataProcessingContext<?, ?> getContext() {
        return handler;
    }
}
