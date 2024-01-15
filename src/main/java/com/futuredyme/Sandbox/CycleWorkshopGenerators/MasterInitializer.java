package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Sandbox.RandomNameGenerator;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;


@Component
@Profile("init")
public class MasterInitializer {

    private final RmWorkshopGenerator rmWorkshopGenerator;

    private final RmUserGenerator rmUserGenerator;

    private final RmCycleGenerator rmCycleGenerator;

    private final SessionFactory sessionFactory;



    public MasterInitializer(RmWorkshopGenerator rmWorkshopGenerator, RmUserGenerator rmUserGenerator, RmCycleGenerator rmCycleGenerator, SessionFactory sessionFactory) {
        this.rmWorkshopGenerator = rmWorkshopGenerator;
        this.rmUserGenerator = rmUserGenerator;
        this.rmCycleGenerator = rmCycleGenerator;
        this.sessionFactory = sessionFactory;
    }

    @PostConstruct
    public void init() {
        runInit(RandomNameGenerator::accept);
        runInit(rmCycleGenerator);
        runInit(rmWorkshopGenerator);
//        runInit(rmUserGenerator);
//        this.initializeTypes.run();
//        this.juddTimetableConstants.run();
//        this.juddCoursePresets.run();
//        this.juddTeachersGenerator.run();
//        this.juddVenueAssetCreation.run();
//        this.juddStudentsGenerator.run();
    }

    public void runInit(Consumer<Session> initConsumer) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            initConsumer.accept(session);
            session.flush();
            tx.commit();
        } catch (Exception e) {
            System.out.println(e);
        }

    }





}
