package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Dto.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.JuddGenerators.Json.InitFromJson;
import com.futuredyme.Sandbox.JuddGenerators.Json.ProviderRoleInitProcessor;
import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;


@Component
@Profile("init")
public class MasterInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private final static String PROVIDER_ROLE_INIT_JSON = System.getenv("provider_role_init");
    private final static String ASSET_ROLE_INIT_JSON = System.getenv("asset_role_init");
    private final static String SCHEMA_NAME = System.getenv("SCHEMA_NAME");

    private static final Logger logger = LoggerFactory.getLogger(MasterInitializer.class);

    private final ApplicationContext applicationContext;
    private final InitializeTypes initializeTypes;
    private final JuddTimetableConstants juddTimetableConstants;
    private final JuddCourseGenerator juddCoursePresets;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final HierarchyTestGenerator hierarchyTestGenerator;
    private final InitializeKnowledgeLabels initializeKnowledgeLabels;
    private final InitializeWorkTaskTypes initializeWorkTaskTypes;
    private final InitFromJson<ProviderRolePostRequest, ProviderRole> initFromJsonProviderRole;
    private final InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson;
    private final JuddCarouselOptimizer juddCarouselOptimizer;
    private final AddRandomProviderSuitabilities addRandomProviderSuitabilities;

    public MasterInitializer(
            ApplicationContext applicationContext,
            InitializeTypes initializeTypes,
            JuddTimetableConstants juddTimetableConstants,
            InitializeKnowledgeLabels initializeKnowledgeLabels,
            InitializeWorkTaskTypes initializeWorkTaskTypes,
            JuddCourseGenerator juddCoursePresets,
            JuddStudentsGenerator juddStudentsGenerator,
            HierarchyTestGenerator hierarchyTestGenerator,
            ProviderRoleInitProcessor initFromJsonProviderRole,
            InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson,
            JuddCarouselOptimizer juddCarouselOptimizer, AddRandomProviderSuitabilities addRandomProviderSuitabilities) {
        this.applicationContext = applicationContext;
        this.initializeTypes = initializeTypes;
        this.juddTimetableConstants = juddTimetableConstants;
        this.initializeKnowledgeLabels = initializeKnowledgeLabels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.hierarchyTestGenerator = hierarchyTestGenerator;
        this.initFromJsonProviderRole = initFromJsonProviderRole;
        this.assetRoleInitFromJson = assetRoleInitFromJson;
        this.juddCarouselOptimizer = juddCarouselOptimizer;
        this.addRandomProviderSuitabilities = addRandomProviderSuitabilities;
    }

    public void init() {
        if (SCHEMA_NAME != null) {
            SchemaContextHolder.setSchema(SCHEMA_NAME);
        }
        this.initializeTypes.run(); // 1
        this.juddTimetableConstants.run(); // 2
        this.initializeKnowledgeLabels.run(); // 3
        this.initializeWorkTaskTypes.run(); // 4
        this.juddCoursePresets.run(); // 5
        this.juddStudentsGenerator.run(); // 6
        juddCarouselOptimizer.run(); // 6.5
          this.hierarchyTestGenerator.run(); // 7
        initFromJsonProviderRole.initEntitiesFromJson(PROVIDER_ROLE_INIT_JSON); // 8
        assetRoleInitFromJson.initEntitiesFromJson(ASSET_ROLE_INIT_JSON); // 9
//        addRandomProviderSuitabilities.accept(0.02F);
    }

    @Override
    public void onApplicationEvent(@NotNull ContextRefreshedEvent event) {
        if (event.getApplicationContext().equals(applicationContext)) {
            this.init();
        }
    }
}
