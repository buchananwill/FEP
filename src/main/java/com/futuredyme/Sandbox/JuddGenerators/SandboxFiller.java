package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Dto.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.Sandbox.JuddGenerators.Json.InitFromJson;
import com.futuredyme.Sandbox.JuddGenerators.Json.ProviderRoleInitProcessor;
import com.microsoft.graph.models.identitygovernance.Run;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


@Component
public class SandboxFiller implements Runnable {

    private final static String PROVIDER_ROLE_INIT_JSON = System.getenv("provider_role_init");
    private final static String ASSET_ROLE_INIT_JSON = System.getenv("asset_role_init");
    private final static String KNOWLEDGE_DOMAINS_INIT = System.getenv("knowledge_domains_init");

    private static final Logger logger = LoggerFactory.getLogger(SandboxFiller.class);

    private final InitializeTypes initializeTypes;
    private final JuddTimetableConstants juddTimetableConstants;
    private final JuddCourseGenerator juddCoursePresets;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final HierarchyTestGenerator hierarchyTestGenerator;
    private final InitializeKnowledgeLabels initializeKnowledgeLabels;
    private final InitializeWorkTaskTypes initializeWorkTaskTypes;
    private final InitFromJson<ProviderRolePostRequest, ProviderRole> initFromJsonProviderRole;
    private final InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson;
    private final InitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain> knowledgeDomainInitFromJson;
    private final JuddCarouselOptimizer juddCarouselOptimizer;
    private final AddRandomProviderSuitabilities addRandomProviderSuitabilities;

    public SandboxFiller(
            InitializeTypes initializeTypes,
            JuddTimetableConstants juddTimetableConstants,
            InitializeKnowledgeLabels initializeKnowledgeLabels,
            InitializeWorkTaskTypes initializeWorkTaskTypes,
            JuddCourseGenerator juddCoursePresets,
            JuddStudentsGenerator juddStudentsGenerator,
            HierarchyTestGenerator hierarchyTestGenerator,
            ProviderRoleInitProcessor initFromJsonProviderRole,
            InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson, InitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain> knowledgeDomainInitFromJson,
            JuddCarouselOptimizer juddCarouselOptimizer,
            AddRandomProviderSuitabilities addRandomProviderSuitabilities) {
        this.initializeTypes = initializeTypes;
        this.juddTimetableConstants = juddTimetableConstants;
        this.initializeKnowledgeLabels = initializeKnowledgeLabels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.hierarchyTestGenerator = hierarchyTestGenerator;
        this.initFromJsonProviderRole = initFromJsonProviderRole;
        this.assetRoleInitFromJson = assetRoleInitFromJson;
        this.knowledgeDomainInitFromJson = knowledgeDomainInitFromJson;
        this.juddCarouselOptimizer = juddCarouselOptimizer;
        this.addRandomProviderSuitabilities = addRandomProviderSuitabilities;
    }


    public void run() {
        this.initializeTypes.run(); // 1
        this.juddTimetableConstants.run(); // 2
        this.knowledgeDomainInitFromJson.initEntitiesFromJson(KNOWLEDGE_DOMAINS_INIT);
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


}
