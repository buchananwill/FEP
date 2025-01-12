package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.futuredyme.ServiceLayers.Utils.StringConventionFormatter;
import com.futuredyme.ServiceLayers.V2.Services.Asset.*;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.*;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Init.InitJsonTemplateService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.*;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.*;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.BuildMetricBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.BuildMetricService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import com.futuredyme.ServiceLayers.V2.Services.Time.*;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesAssignmentBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries.WorkProjectSeriesAssignmentService;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.TaskSourceCycleSubspanGroupMetricBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Metrics.TaskSourceCycleSubspanGroupMetricService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.StaticDeliveryAllocationItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.WorkSchemaBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.WorkSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkSchema.WorkSchemaNode.*;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.*;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.ui.UserGuideMarkdownBatchService;
import com.futuredyme.ServiceLayers.V2.Services.ui.UserGuideMarkdownService;

import java.util.Arrays;

public enum DtoDefinition {

    ASSET(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetService.class,
AssetBatchService.class
            )
    ),

    ASSET_ROLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleService.class,
AssetRoleBatchService.class
            )
    ),

    ASSET_ROLE_AVAILABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleAvailabilityService.class, null
            )
    ),

    ASSET_ROLE_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleTypeService.class,
AssetRoleTypeBatchService.class
            )
    ),

    ASSET_ROLE_TYPE_WORK_TYPE_SUITABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetRoleSuitabilityService.class, null

            )
    ),

    ASSET_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    AssetTypeService.class,
AssetTypeBatchService.class
            )
    ),

    BUILD_METRIC(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    BuildMetricService.class,
                    BuildMetricBatchService.class
            )
    ),

    CAROUSEL(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselService.class,
CarouselBatchService.class
            )
    ),

    CAROUSEL_GROUP(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselGroupService.class,
CarouselGroupBatchService.class
            )
    ),

    CAROUSEL_GROUP_OPTION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselGroupOptionService.class,
null
            )
    ),

    CAROUSEL_OPTION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselOptionService.class,
null
            )
    ),

    /*
    CAROUSEL_ORDER(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselOrderService.class,
CarouselOrderBatchService.class
            )
    ),
     */

    CAROUSEL_ORDER_ITEM(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CarouselOrderItemService.class,
                    null
            )
    ),

    CYCLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CycleService.class,
CycleBatchService.class
            )
    ),

    CYCLE_SUBSPAN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CycleSubspanService.class,
CycleSubspanBatchService.class
            )
    ),

    CYCLE_SUBSPAN_GROUP(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    CycleSubspanGroupService.class,
CycleSubspanGroupBatchService.class
            )
    ),

    INIT_JSON_TEMPLATE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    InitJsonTemplateService.class,
                    InitJsonTemplateBatchService.class
            )
    ),

    KNOWLEDGE_DOMAIN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    KnowledgeDomainService.class,
KnowledgeDomainBatchService.class
            )
    ),

    KNOWLEDGE_LEVEL(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    KnowledgeLevelService.class,
KnowledgeLevelBatchService.class
            )
    ),

    KNOWLEDGE_LEVEL_SERIES(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    KnowledgeLevelSeriesService.class,
KnowledgeLevelSeriesBatchService.class
            )
    ),

    ORGANIZATION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    OrganizationService.class,
OrganizationBatchService.class
            )
    ),

    ORGANIZATION_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    OrganizationTypeService.class,
OrganizationTypeBatchService.class
            )
    ),

    PERSON(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    PersonService.class,
PersonBatchService.class
            )
    ),

    /*
    QUEUE_TREE_NODE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    QueueTreeNodeService.class,
QueueTreeNodeBatchService.class
            )
    ),
     */

    PROVIDER_ROLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleService.class,
ProviderRoleBatchService.class
            )
    ),

    PROVIDER_ROLE_AVAILABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleAvailabilityService.class,
null
            )
    ),

    PROVIDER_ROLE_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleTypeService.class,
ProviderRoleTypeBatchService.class
            )
    ),

    PROVIDER_ROLE_TYPE_WORK_TYPE_SUITABILITY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ProviderRoleSuitabilityService.class,
                    null
            )
    ),

    RESOURCE_REQUIREMENT_ITEM(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ResourceRequirementItemService.class,
ResourceRequirementItemBatchService.class
            )
    ),

    SCHEDULE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    ScheduleService.class,
            null
            )
    ),

    STATIC_DELIVERY_ALLOCATION_ITEM(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    StaticDeliveryAllocationItemService.class,
StaticDeliveryAllocationItemBatchService.class
            )
    ),

    TIME_DIVISION(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    TimeDivisionService.class,
TimeDivisionBatchService.class
            )
    ),

    TIME_SPAN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    TimeSpanService.class,
TimeSpanBatchService.class
            )
    ),

    USER_GUIDE_MARKDOWN(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {
                    },
                    () -> new TypeReference<>() {
                    },
                    UserGuideMarkdownService.class,
                    UserGuideMarkdownBatchService.class
            )
    ),

    USER_ROLE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    UserRoleService.class,
UserRoleBatchService.class
            )
    ),

    USER_ROLE_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    UserRoleTypeService.class,
UserRoleTypeBatchService.class
            )
    ),

    /*
    WORK_PROJECT_SERIES(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkProjectSeriesService.class,
WorkProjectSeriesBatchService.class
            )
    ),
     */

    WORK_PROJECT_SERIES_ASSIGNMENT(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkProjectSeriesAssignmentService.class,
WorkProjectSeriesAssignmentBatchService.class
            )
    ),

    TASK_SOURCE_CYCLE_SUBSPAN_GROUP_METRIC(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    TaskSourceCycleSubspanGroupMetricService.class,
TaskSourceCycleSubspanGroupMetricBatchService.class
            )
    ),

    WORK_SCHEMA(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkSchemaService.class,
                    WorkSchemaBatchService.class
            )
    ),

    WORK_SCHEMA_NODE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeService.class,
                    WorkSchemaNodeBatchService.class
            )
    ),

    WORK_SCHEMA_NODE_ASSIGNMENT(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkSchemaNodeAssignmentService.class,
                    WorkSchemaNodeAssignmentBatchService.class
            )
    ),

    WORK_TYPE(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkTypeService.class,
                    WorkTypeBatchService.class
            )
    ),

    WORK_TYPE_CATEGORY(
            new DtoProcessingContext<>(
                    () -> new TypeReference<>() {},
                    () -> new TypeReference<>() {},
                    WorkTypeCategoryService.class,
                    WorkTypeCategoryBatchService.class
            )
    );


    ;

    private final DtoProcessingContext<?, ?, ?> handler;

    DtoDefinition(DtoProcessingContext<?, ?, ?> dataProcessingContext) {
        this.handler = dataProcessingContext;
    }

    public static DtoDefinition fromUrlVariable(String name) {
        return DtoDefinition.valueOf(StringConventionFormatter.kebabToUpperSnakeCase(name));
    }

    public static DtoProcessingContext<?,?, ?> getProcessingContextFromUrlVariable(String name) {
        return DtoDefinition.fromUrlVariable(name).getContext();
    }

    public static boolean includes(String s) {
        return Arrays.stream(DtoDefinition.values())
                .anyMatch(e -> e.name().equals(s));
    }


    public DtoProcessingContext<?, ?, ?> getContext() {
        return handler;
    }
}
