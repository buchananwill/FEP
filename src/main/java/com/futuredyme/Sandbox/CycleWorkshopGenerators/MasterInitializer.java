package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import com.futuredyme.Sandbox.JuddGenerators.*;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.concurrent.ScheduledFuture;
import java.util.function.Consumer;


@Component
@Profile("init")
public class MasterInitializer {

    private final RmMechanicGenerator rmMechanicGenerator;

    private final RmUserGenerator rmUserGenerator;

    private final RmCycleGenerator rmCycleGenerator;

    private final SessionFactory sessionFactory;



    public MasterInitializer(RmMechanicGenerator rmMechanicGenerator, RmUserGenerator rmUserGenerator, RmCycleGenerator rmCycleGenerator, SessionFactory sessionFactory) {
        this.rmMechanicGenerator = rmMechanicGenerator;
        this.rmUserGenerator = rmUserGenerator;
        this.rmCycleGenerator = rmCycleGenerator;
        this.sessionFactory = sessionFactory;
    }

    @PostConstruct
    public void init() {
        runInit(rmCycleGenerator);
        runInit(rmMechanicGenerator);
        runInit(rmUserGenerator);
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
