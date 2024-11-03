package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.Dto.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.Sandbox.SchoolGenerators.Json.InitAutoCarouselGroupOptionsFromJson;
import com.futuredyme.Sandbox.SchoolGenerators.Json.InitFromJson;
import com.futuredyme.Sandbox.SchoolGenerators.Json.InitWorkSchemaNodesFromJson;
import com.futuredyme.Sandbox.SchoolGenerators.Json.ProviderRoleInitProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


@Component
public class SandboxFiller implements Runnable {

    private final static String PROVIDER_ROLE_INIT_JSON = System.getenv("provider_role_init");
    private final static String ASSET_ROLE_INIT_JSON = System.getenv("asset_role_init");
    private final static String KNOWLEDGE_DOMAINS_INIT = System.getenv("knowledge_domains_init");
    private final static String WORK_SCHEMA_NODES_INIT = System.getenv("work_schema_nodes_init");
    private final static String AUTO_CAROUSEL_GROUP_OPTIONS_INIT = System.getenv("auto_carousel_group_options");

    private static final Logger logger = LoggerFactory.getLogger(SandboxFiller.class);

    private final InitializeTypes initializeTypes;
    private final JuddTimetableConstants juddTimetableConstants;
    private final SchoolStudentsGenerator schoolStudentsGenerator;
    private final HierarchyTestGenerator hierarchyTestGenerator;
    private final InitializeKnowledgeLevels initializeKnowledgeLevels;
    private final InitializeWorkTaskTypes initializeWorkTaskTypes;
    private final InitFromJson<ProviderRolePostRequest, ProviderRole> initFromJsonProviderRole;
    private final InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson;
    private final InitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain> knowledgeDomainInitFromJson;
    private final CarouselOptimizer carouselOptimizer;
    private final AddRandomProviderSuitabilities addRandomProviderSuitabilities;
    private final InitFromJson<WorkSchemaNodeManualDefinitionDto, WorkSchemaNode> initWorkSchemaNodesFromJson;
    private final InitFromJson<AutoCarouselGroupOptionDto, CarouselGroupOption> initAutoCarouselGroupOptionsFromJson;

    public SandboxFiller(
            InitializeTypes initializeTypes,
            JuddTimetableConstants juddTimetableConstants,
            InitializeKnowledgeLevels initializeKnowledgeLevels,
            InitializeWorkTaskTypes initializeWorkTaskTypes,
            SchoolStudentsGenerator schoolStudentsGenerator,
            HierarchyTestGenerator hierarchyTestGenerator,
            ProviderRoleInitProcessor initFromJsonProviderRole,
            InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson, InitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain> knowledgeDomainInitFromJson,
            CarouselOptimizer carouselOptimizer,
            AddRandomProviderSuitabilities addRandomProviderSuitabilities, InitWorkSchemaNodesFromJson initWorkSchemaNodesFromJson, InitAutoCarouselGroupOptionsFromJson initAutoCarouselGroupOptionsFromJson) {
        this.initializeTypes = initializeTypes;
        this.juddTimetableConstants = juddTimetableConstants;
        this.initializeKnowledgeLevels = initializeKnowledgeLevels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
        this.schoolStudentsGenerator = schoolStudentsGenerator;
        this.hierarchyTestGenerator = hierarchyTestGenerator;
        this.initFromJsonProviderRole = initFromJsonProviderRole;
        this.assetRoleInitFromJson = assetRoleInitFromJson;
        this.knowledgeDomainInitFromJson = knowledgeDomainInitFromJson;
        this.carouselOptimizer = carouselOptimizer;
        this.addRandomProviderSuitabilities = addRandomProviderSuitabilities;
        this.initWorkSchemaNodesFromJson = initWorkSchemaNodesFromJson;
        this.initAutoCarouselGroupOptionsFromJson = initAutoCarouselGroupOptionsFromJson;
    }


    public void run() {
        this.initializeTypes.run(); // 1: 247
        this.juddTimetableConstants.run(); // 2: 172
        this.knowledgeDomainInitFromJson.initEntitiesFromJson(KNOWLEDGE_DOMAINS_INIT); // 3: 45
        this.initializeKnowledgeLevels.run(); // 4: 20
        this.initializeWorkTaskTypes.run(); // 5: 194
        initWorkSchemaNodesFromJson.initEntitiesFromJson(WORK_SCHEMA_NODES_INIT); // 6: 379
        initAutoCarouselGroupOptionsFromJson.initEntitiesFromJson(AUTO_CAROUSEL_GROUP_OPTIONS_INIT); // 7: 182
        this.schoolStudentsGenerator.run(); // 8: 681
        carouselOptimizer.run(); // 9: 524
          this.hierarchyTestGenerator.run(); // 10: 485
        initFromJsonProviderRole.initEntitiesFromJson(PROVIDER_ROLE_INIT_JSON); // 11: 381
        assetRoleInitFromJson.initEntitiesFromJson(ASSET_ROLE_INIT_JSON); // 12: 64



//        addRandomProviderSuitabilities.accept(0.02F);
    }



}
