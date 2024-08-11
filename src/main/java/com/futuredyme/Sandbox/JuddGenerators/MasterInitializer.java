package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Dto.Bespoke.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.JuddGenerators.Json.InitFromJson;
import com.futuredyme.Sandbox.JuddGenerators.Json.ProviderRoleInitProcessor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;


@Component
@Profile("init-judd")
public class MasterInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private final static String PROVIDER_ROLE_INIT_JSON = System.getenv("provider_role_init");
    private final static String ASSET_ROLE_INIT_JSON = System.getenv("asset_role_init");

    private static final Logger logger = LoggerFactory.getLogger(MasterInitializer.class);

    private final ApplicationContext applicationContext;

    private final InitializeTypes initializeTypes;
    private final JuddCourseGenerator juddCoursePresets;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final JuddTimetableConstants juddTimetableConstants;
    private final SessionFactory sessionFactory;
    private final HierarchyTestGenerator hierarchyTestGenerator;
    private final InitializeServiceCategoryLabels initializeServiceCategoryLabels;
    private final InitializeWorkTaskTypes initializeWorkTaskTypes;
    private final InitFromJson<ProviderRolePostRequest, ProviderRole> initFromJsonProviderRole;
    private final InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson;

    public MasterInitializer(
            ApplicationContext applicationContext,
            InitializeTypes initializeTypes,
            JuddCourseGenerator juddCoursePresets,
            JuddStudentsGenerator juddStudentsGenerator,
            JuddTimetableConstants juddTimetableConstants,
            SessionFactory sessionFactory,
            HierarchyTestGenerator hierarchyTestGenerator,
            InitializeServiceCategoryLabels initializeServiceCategoryLabels,
            InitializeWorkTaskTypes initializeWorkTaskTypes,
            ProviderRoleInitProcessor initFromJsonProviderRole,
            InitFromJson<AssetRolePostRequest, AssetRole> assetRoleInitFromJson) {
        this.applicationContext = applicationContext;

        this.initializeTypes = initializeTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.juddTimetableConstants = juddTimetableConstants;
        this.sessionFactory = sessionFactory;
        this.hierarchyTestGenerator = hierarchyTestGenerator;
        this.initializeServiceCategoryLabels = initializeServiceCategoryLabels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
        this.initFromJsonProviderRole = initFromJsonProviderRole;
        this.assetRoleInitFromJson = assetRoleInitFromJson;
    }

    public void init() {
        this.initializeTypes.run(); // 1
        this.juddTimetableConstants.run(); // 2
        runInit(this.initializeServiceCategoryLabels); // 3
        runInit(this.initializeWorkTaskTypes); // 4
        this.juddCoursePresets.run(); // 5
        this.juddStudentsGenerator.run(); // 6
        runInit(this.hierarchyTestGenerator); // 7
        initFromJsonProviderRole.initEntitiesFromJson(PROVIDER_ROLE_INIT_JSON); // 8
        assetRoleInitFromJson.initEntitiesFromJson(ASSET_ROLE_INIT_JSON); // 9
    }

    public void runInit(Consumer<Session> initConsumer) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {

            try {
                tx = session.beginTransaction();
                initConsumer.accept(session);
                session.flush();
                tx.commit();
            } catch (Exception e) {
                logger.error(e.getMessage());
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                throw new RuntimeException(e);
            }
        } catch (Exception e) {
            System.out.println(e);
        }

    }


    @Override
    public void onApplicationEvent(@NotNull ContextRefreshedEvent event) {
        if (event.getApplicationContext().equals(applicationContext)) {
            this.init();
        }
    }
}
