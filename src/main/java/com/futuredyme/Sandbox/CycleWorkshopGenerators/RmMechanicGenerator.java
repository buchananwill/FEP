package com.futuredyme.Sandbox.CycleWorkshopGenerators;


import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Schema.Builder;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Consumer;


@Component
public class RmMechanicGenerator implements Consumer<Session> {


    public static final String BRONZE_BICYCLE_SERVICE = "Bronze Bicycle Service";

    @Override
    public void accept(Session session) {
        Random random = new Random();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();
        List<Person> people = Utils.generatePersons(10, randomNameGenerator);
        people.forEach(session::persist);
        ServiceCategory bikeServices = new ServiceCategory.Builder()
                .setName("Bicycles")
                .setKnowledgeDomainDescriptor("Expertise Type")
                .setKnowledgeLevelDescriptor("Mastery")
                .build();
        session.persist(bikeServices);

        KnowledgeDomain pedalBikes = new KnowledgeDomain("Pedal Bikes", bikeServices);
        KnowledgeLevel bronze = new KnowledgeLevel("Bronze", bikeServices, 1);
        session.persist(pedalBikes);
        session.persist(bronze);

        List<ProviderRole> providerRoles = people.stream().map(person -> new ProviderRole(pedalBikes, person).setName("Mechanic - " + person.getPersonalAndFamilyNames())).toList();
        providerRoles.forEach(session::persist);
        RootGraph<CycleSubspan> entityGraph = session.createEntityGraph(CycleSubspan.class, CycleSubspan.GRAPH);
        List<CycleSubspan> cycleSubspans = session.createSelectionQuery("from CycleSubspan cs ", CycleSubspan.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
        List<CycleSubspan> list = cycleSubspans.stream().filter(cycleSubspan -> cycleSubspan.getStartTime().isAfter(LocalTime.of(7, 55)) && cycleSubspan.getEndTime().isBefore(LocalTime.of(17, 5))).toList();
        for (ProviderRole providerRole : providerRoles) {
            List<ProviderAvailability> providerAvailabilities = new ArrayList<>();
            for (CycleSubspan cycleSubspan : list) {
                providerAvailabilities.add(new ProviderAvailability(providerRole, cycleSubspan));
            }
            providerAvailabilities.forEach(session::persist);
        }

        OutcomeBasedValidation completedService = new OutcomeBasedValidation();
        completedService.setName("Completed Service");


        ServiceProductType bronzeBicycleService = new ServiceProductType.Builder()
                .setName(BRONZE_BICYCLE_SERVICE)
                .setDeliveryValidationType(completedService)
                .setKnowledgeDomain(pedalBikes)
                .setKnowledgeLevel(bronze)
                .setServiceCategory(bikeServices)
                .build();

        providerRoles.stream().map(
                        pr -> new ServiceCompetency(pr)
                                .setCompetencyRating(random.nextFloat(1, 10))
                                .setServiceProductType(bronzeBicycleService)
                )
                .forEach(session::persist);

        ServiceProductSeriesSchema bronzeServiceSchema = new Builder(bronzeBicycleService)
                .setAllocationType(AllocationType.INDEPENDENT)
                .setLessonBandwidth(1)
                .setLessonTokens(List.of(3))
                .setTeachersPerStudentBox(1F)
                .build();

        bronzeServiceSchema.setName(BRONZE_BICYCLE_SERVICE);

        session.persist(bronzeServiceSchema);


    }

}
