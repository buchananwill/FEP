package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.V2.Services.Asset.*;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.*;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.BuildMetricService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import com.futuredyme.ServiceLayers.V2.Services.Time.*;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesAssignmentService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesMetricService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.StaticDeliveryAllocationItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeAssignmentService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.ResourceRequirementItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;

public enum DtoDefinition {

    ASSET(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetService.class
            )
    ),

    ASSET_ROLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleService.class
            )
    ),

    ASSET_ROLE_AVAILABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleAvailabilityService.class
            )
    ),

    ASSET_ROLE_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleTypeService.class
            )
    ),

    ASSET_ROLE_TYPE_WORK_TASK_TYPE_SUITABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleSuitabilityService.class
            )
    ),

    ASSET_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetTypeService.class
            )
    ),

    BUILD_METRIC(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    BuildMetricService.class
            )
    ),

    CAROUSEL(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselService.class
            )
    ),

    CAROUSEL_GROUP(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselGroupService.class
            )
    ),

    CAROUSEL_GROUP_OPTION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselGroupOptionService.class
            )
    ),

    CAROUSEL_OPTION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselOptionService.class
            )
    ),

    /*
    CAROUSEL_ORDER(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselOrderService.class
            )
    ),
     */

    CAROUSEL_ORDER_ITEM(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselOrderItemService.class
            )
    ),

    CYCLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CycleService.class
            )
    ),

    CYCLE_SUBSPAN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CycleSubspanService.class
            )
    ),

    CYCLE_SUBSPAN_GROUP(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CycleSubspanGroupService.class
            )
    ),

    KNOWLEDGE_DOMAIN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    KnowledgeDomainService.class
            )
    ),

    KNOWLEDGE_LEVEL(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    KnowledgeLevelService.class
            )
    ),

    KNOWLEDGE_LEVEL_SERIES(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    KnowledgeLevelSeriesService.class
            )
    ),

    ORGANIZATION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    OrganizationService.class
            )
    ),

    ORGANIZATION_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    OrganizationTypeService.class
            )
    ),

    PERSON(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    PersonService.class
            )
    ),

    /*
    QUEUE_TREE_NODE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    QueueTreeNodeService.class
            )
    ),
     */

    PROVIDER_ROLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleService.class
            )
    ),

    PROVIDER_ROLE_AVAILABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleAvailabilityService.class
            )
    ),

    PROVIDER_ROLE_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleTypeService.class
            )
    ),

    PROVIDER_ROLE_TYPE_WORK_TASK_TYPE_SUITABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleSuitabilityService.class
            )
    ),

    RESOURCE_REQUIREMENT_ITEM(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ResourceRequirementItemService.class
            )
    ),

    SCHEDULE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ScheduleService.class
            )
    ),

    STATIC_DELIVERY_ALLOCATION_ITEM(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    StaticDeliveryAllocationItemService.class
            )
    ),

    TIME_DIVISION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    TimeDivisionService.class
            )
    ),

    TIME_SPAN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    TimeSpanService.class
            )
    ),

    USER_ROLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    UserRoleService.class
            )
    ),

    USER_ROLE_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    UserRoleTypeService.class
            )
    ),

    /*
    WORK_PROJECT_SERIES(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkProjectSeriesService.class
            )
    ),
     */

    WORK_PROJECT_SERIES_ASSIGNMENT(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkProjectSeriesAssignmentService.class
            )
    ),

    WORK_PROJECT_SERIES_METRIC(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkProjectSeriesMetricService.class
            )
    ),

    WORK_PROJECT_SERIES_SCHEMA(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkProjectSeriesSchemaService.class
            )
    ),

    WORK_SCHEMA_NODE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeService.class
            )
    ),

    WORK_SCHEMA_NODE_ASSIGNMENT(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeAssignmentService.class
            )
    ),

    WORK_TASK_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkTaskTypeService.class
            )
    );


    ;

    private final DtoProcessingContext<?, ?> handler;

    DtoDefinition(DtoProcessingContext<?, ?> dataProcessingContext) {
        this.handler = dataProcessingContext;
    }

    public static DtoDefinition fromUrlVariable(String name) {
        return DtoDefinition.valueOf(name.replace("-", "_").toUpperCase());
    }

    public static DtoProcessingContext<?,?> getProcessingContextFromUrlVariable(String name) {
        return DtoDefinition.fromUrlVariable(name).getContext();
    }

    public DtoProcessingContext<?, ?> getContext() {
        return handler;
    }
}
