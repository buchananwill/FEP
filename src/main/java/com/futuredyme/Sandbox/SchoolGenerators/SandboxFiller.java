package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Dto.*;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.Sandbox.SchoolGenerators.Json.InitAutoCarouselGroupOptionsFromJson;
import com.futuredyme.Sandbox.SchoolGenerators.Json.InitFromJson;
import com.futuredyme.Sandbox.SchoolGenerators.Json.InitWorkSchemaNodesFromJson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
public class SandboxFiller implements Runnable {

    private final static String PROVIDER_ROLE_INIT_JSON = System.getenv("provider_role_init");
    private final static String ASSET_ROLE_INIT_JSON = System.getenv("asset_role_init");
    private final static String KNOWLEDGE_DOMAINS_INIT = System.getenv("knowledge_domains_init");
    private final static String WORK_SCHEMA_NODES_INIT = System.getenv("work_schema_nodes_init");
    private final static String AUTO_CAROUSEL_GROUP_OPTIONS_INIT = System.getenv("auto_carousel_group_options");

    private static final Logger logger = LoggerFactory.getLogger(SandboxFiller.class);
    private static final String ORGANIZATION_WORK_HIERARCHY = System.getenv("organization_work_hierarchy");
    private static final String CAROUSEL_ORDER_JSON_INIT = System.getenv("carousel_order_summaries");

    private final InitializeTypes initializeTypes;
    private final JuddTimetableConstants juddTimetableConstants;
    private final SchoolStudentsGenerator schoolStudentsGenerator;
    private final InitFromJson<OrganizationWorkHierarchyDto, Organization> initWorkHierarchy;
    private final InitializeKnowledgeLevels initializeKnowledgeLevels;
    private final InitializeWorkTaskTypes initializeWorkTaskTypes;
    private final InitFromJson<RolePostRequest<PersonDto>, ProviderRole> initFromJsonProviderRole;
    private final InitFromJson<RolePostRequest<AssetDto>, AssetRole> assetRoleInitFromJson;
    private final InitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain> knowledgeDomainInitFromJson;
    private final InitFromJson<CarouselOrderSummaryDto, CarouselOrder> carouselOrderSummaryDtoCarouselOrderInitFromJson;
    private final CarouselOptimizer carouselOptimizer;
    private final AddRandomProviderSuitabilities addRandomProviderSuitabilities;
    private final InitFromJson<WorkSchemaNodeManualDefinitionDto, WorkSchemaNode> initWorkSchemaNodesFromJson;
    private final InitFromJson<AutoCarouselGroupOptionDto, CarouselGroupOption> initAutoCarouselGroupOptionsFromJson;

    public SandboxFiller(
            InitializeTypes initializeTypes,
            JuddTimetableConstants juddTimetableConstants, InitFromJson<OrganizationWorkHierarchyDto, Organization> initWorkHierarchy,
            InitializeKnowledgeLevels initializeKnowledgeLevels,
            InitializeWorkTaskTypes initializeWorkTaskTypes,
            SchoolStudentsGenerator schoolStudentsGenerator,
            InitFromJson<RolePostRequest<PersonDto>, ProviderRole> initFromJsonProviderRole,
            InitFromJson<RolePostRequest<AssetDto>, AssetRole> assetRoleInitFromJson, InitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain> knowledgeDomainInitFromJson, InitFromJson<CarouselOrderSummaryDto, CarouselOrder> carouselOrderSummaryDtoCarouselOrderInitFromJson,
            CarouselOptimizer carouselOptimizer,
            AddRandomProviderSuitabilities addRandomProviderSuitabilities, InitWorkSchemaNodesFromJson initWorkSchemaNodesFromJson, InitAutoCarouselGroupOptionsFromJson initAutoCarouselGroupOptionsFromJson) {
        this.initializeTypes = initializeTypes;
        this.juddTimetableConstants = juddTimetableConstants;
        this.initWorkHierarchy = initWorkHierarchy;
        this.initializeKnowledgeLevels = initializeKnowledgeLevels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
        this.schoolStudentsGenerator = schoolStudentsGenerator;
        this.initFromJsonProviderRole = initFromJsonProviderRole;
        this.assetRoleInitFromJson = assetRoleInitFromJson;
        this.knowledgeDomainInitFromJson = knowledgeDomainInitFromJson;
        this.carouselOrderSummaryDtoCarouselOrderInitFromJson = carouselOrderSummaryDtoCarouselOrderInitFromJson;
        this.carouselOptimizer = carouselOptimizer;
        this.addRandomProviderSuitabilities = addRandomProviderSuitabilities;
        this.initWorkSchemaNodesFromJson = initWorkSchemaNodesFromJson;
        this.initAutoCarouselGroupOptionsFromJson = initAutoCarouselGroupOptionsFromJson;
    }


    public void run() {
        this.initializeTypes.run(); // 1
        this.juddTimetableConstants.run(); // 2
        this.knowledgeDomainInitFromJson.initEntitiesFromJson(KNOWLEDGE_DOMAINS_INIT); // 3
        this.initializeKnowledgeLevels.run(); // 4
        this.initializeWorkTaskTypes.run(); // 5
        initWorkSchemaNodesFromJson.initEntitiesFromJson(WORK_SCHEMA_NODES_INIT); // 6
        initWorkHierarchy.initEntitiesFromJson(ORGANIZATION_WORK_HIERARCHY);
        initAutoCarouselGroupOptionsFromJson.initEntitiesFromJson(AUTO_CAROUSEL_GROUP_OPTIONS_INIT); // 7
//        this.schoolStudentsGenerator.run(); // 8
        carouselOrderSummaryDtoCarouselOrderInitFromJson.initEntitiesFromJson(CAROUSEL_ORDER_JSON_INIT);
        carouselOptimizer.run(); // 9
        initFromJsonProviderRole.initEntitiesFromJson(PROVIDER_ROLE_INIT_JSON); // 11
        assetRoleInitFromJson.initEntitiesFromJson(ASSET_ROLE_INIT_JSON); // 12



//        addRandomProviderSuitabilities.accept(0.02F);
    }



}
