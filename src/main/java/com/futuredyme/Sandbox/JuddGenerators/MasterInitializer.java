package com.futuredyme.Sandbox.JuddGenerators;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors.ProviderRoleBulkRequestProcessor;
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

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;


@Component
@Profile("init-judd")
public class MasterInitializer implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger logger = LoggerFactory.getLogger(MasterInitializer.class);
    private final ObjectMapper objectMapper;

    private final ApplicationContext applicationContext;

    private final InitializeTypes initializeTypes;
    private final JuddCourseGenerator juddCoursePresets;
    private final JuddVenueAssetCreation juddVenueAssetCreation;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final JuddTimetableConstants juddTimetableConstants;
    private final ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor;

    private final SessionFactory sessionFactory;

    private final HierarchyTestGenerator hierarchyTestGenerator;

    private final InitializeServiceCategoryLabels initializeServiceCategoryLabels;

    private final InitializeWorkTaskTypes initializeWorkTaskTypes;

    public MasterInitializer(ApplicationContext applicationContext, InitializeTypes initializeTypes, JuddCourseGenerator juddCoursePresets, ObjectMapper objectMapper, JuddVenueAssetCreation juddVenueAssetCreation, JuddStudentsGenerator juddStudentsGenerator, JuddTimetableConstants juddTimetableConstants, ProviderRoleBulkRequestProcessor providerRoleBulkRequestProcessor, SessionFactory sessionFactory, HierarchyTestGenerator hierarchyTestGenerator, InitializeServiceCategoryLabels initializeServiceCategoryLabels, InitializeWorkTaskTypes initializeWorkTaskTypes) {
        this.applicationContext = applicationContext;

        this.initializeTypes = initializeTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.objectMapper = objectMapper;
        this.juddVenueAssetCreation = juddVenueAssetCreation;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.juddTimetableConstants = juddTimetableConstants;
        this.providerRoleBulkRequestProcessor = providerRoleBulkRequestProcessor;
        this.sessionFactory = sessionFactory;
        this.hierarchyTestGenerator = hierarchyTestGenerator;
        this.initializeServiceCategoryLabels = initializeServiceCategoryLabels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
    }

    public void init() {
        this.initializeTypes.run(); // 1
        runInit(this.initializeServiceCategoryLabels); // 2
        runInit(this.initializeWorkTaskTypes); // 3
        this.juddCoursePresets.run(); // 4
        this.juddTimetableConstants.run(); // 5
        this.juddVenueAssetCreation.run(); // 6
        this.juddStudentsGenerator.run(); // 7
        runInit(this.hierarchyTestGenerator); // 8
        this.initProvidersFromJson();
    }

    private void initProvidersFromJson() {
        try {
            // Replace with the path to your JSON file
            File jsonFile = new File("Other Resources/initJsonData/providerRoleBulkRepeatRequestList.json");

            // Parse JSON file to an object of MyClass
            List<BulkRepeatPostRequest<ProviderRolePostRequest>> requestList = objectMapper.readValue(jsonFile, new TypeReference<>() {
            });

            // Print the parsed object
            List<List<ProviderRole>> list = requestList.stream().map(providerRoleBulkRequestProcessor::handleBulkRequest).toList();

        } catch (IOException e) {
            e.printStackTrace();
        }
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
