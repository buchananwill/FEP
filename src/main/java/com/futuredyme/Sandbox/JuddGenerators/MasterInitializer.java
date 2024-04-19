package com.futuredyme.Sandbox.JuddGenerators;

import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;


@Component
@Profile("init-judd")
public class MasterInitializer {

    private static final Logger logger = LoggerFactory.getLogger(MasterInitializer.class);

    private final InitializeTypes initializeTypes;
    private final JuddCourseGenerator juddCoursePresets;
    private final JuddTeachersGenerator juddTeachersGenerator;
    private final JuddVenueAssetCreation juddVenueAssetCreation;
    private final JuddStudentsGenerator juddStudentsGenerator;
    private final JuddTimetableConstants juddTimetableConstants;

    private final SessionFactory sessionFactory;

    private final HierarchyTestGenerator hierarchyTestGenerator;

    private final InitializeServiceCategoryLabels initializeServiceCategoryLabels;

    private final InitializeWorkTaskTypes initializeWorkTaskTypes;

    public MasterInitializer(InitializeTypes initializeTypes, JuddCourseGenerator juddCoursePresets, JuddTeachersGenerator juddTeachersGenerator, JuddVenueAssetCreation juddVenueAssetCreation, JuddStudentsGenerator juddStudentsGenerator, JuddTimetableConstants juddTimetableConstants, SessionFactory sessionFactory, HierarchyTestGenerator hierarchyTestGenerator, InitializeServiceCategoryLabels initializeServiceCategoryLabels, InitializeWorkTaskTypes initializeWorkTaskTypes) {

        this.initializeTypes = initializeTypes;
        this.juddCoursePresets = juddCoursePresets;
        this.juddTeachersGenerator = juddTeachersGenerator;
        this.juddVenueAssetCreation = juddVenueAssetCreation;
        this.juddStudentsGenerator = juddStudentsGenerator;
        this.juddTimetableConstants = juddTimetableConstants;
        this.sessionFactory = sessionFactory;
        this.hierarchyTestGenerator = hierarchyTestGenerator;
        this.initializeServiceCategoryLabels = initializeServiceCategoryLabels;
        this.initializeWorkTaskTypes = initializeWorkTaskTypes;
    }

    @PostConstruct
    public void init() {
//        this.initializeTypes.run(); // 1
//        runInit(this.initializeServiceCategoryLabels); // 2
//        runInit(this.initializeWorkTaskTypes); // 3
//        this.juddCoursePresets.run(); // 4
//        this.juddTimetableConstants.run(); // 5
//        this.juddTeachersGenerator.run(); // 6
//        this.juddVenueAssetCreation.run(); // 7
//        this.juddStudentsGenerator.run(); // 9
//        runInit(this.hierarchyTestGenerator); // 8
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





}
