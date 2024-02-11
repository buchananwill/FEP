package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import com.futuredyme.Sandbox.JuddGenerators.JuddVenueAssetCreation;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.CustomerOrderDto;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Consumer;


@Component
@Profile("init")
public class MasterInitializer {

    private final RestClient citrusLimeAPI;
    private final RmWorkshopGenerator rmWorkshopGenerator;

    private final ProductAssemblyGenerator productAssemblyGenerator;

    private final RmUserGenerator rmUserGenerator;

    private final RmCycleGenerator rmCycleGenerator;

    private final SessionFactory sessionFactory;

    private final JuddVenueAssetCreation juddVenueAssetCreation;

    private final InitializeTypes initializeTypes;



    public MasterInitializer(RestClient citrusLimeAPI, RmWorkshopGenerator rmWorkshopGenerator, ProductAssemblyGenerator productAssemblyGenerator, RmUserGenerator rmUserGenerator, RmCycleGenerator rmCycleGenerator, SessionFactory sessionFactory, JuddVenueAssetCreation juddVenueAssetCreation, InitializeTypes initializeTypes) {
        this.citrusLimeAPI = citrusLimeAPI;
        this.rmWorkshopGenerator = rmWorkshopGenerator;
        this.productAssemblyGenerator = productAssemblyGenerator;
        this.rmUserGenerator = rmUserGenerator;
        this.rmCycleGenerator = rmCycleGenerator;
        this.sessionFactory = sessionFactory;
        this.juddVenueAssetCreation = juddVenueAssetCreation;
        this.initializeTypes = initializeTypes;
    }

    @PostConstruct
    public void init() {


//        getCustomerOrders();

        try {
//            runInit(RandomNameGenerator::accept);
//            runInit(rmCycleGenerator);
//            runInit(rmWorkshopGenerator);
//            runInit(rmUserGenerator);
//            this.initializeTypes.run();
//            this.juddVenueAssetCreation.run();
            runInit(productAssemblyGenerator);
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);
        }
//        this.juddTimetableConstants.run();
//        this.juddCoursePresets.run();
//        this.juddTeachersGenerator.run();
//        this.juddStudentsGenerator.run();
    }

    private void getCustomerOrders() {
        List<CustomerOrderDto> body = citrusLimeAPI.get()
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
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
