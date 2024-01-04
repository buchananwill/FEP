package com.futuredyme.Sandbox.CycleWorkshopGenerators;


import com.futuredyme.DomainData.EducationScheduling.School.CourseCache;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddGenerators.DepartmentInitContainer;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.futuredyme.GenericData.PhysicalEntities.TestPersistence.persistEntityList;


@Component
public class RmMechanicGenerator implements Consumer<Session> {


    @Override
    public void accept(Session session) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator(session);
        List<Person> people = Utils.generatePersons(10, randomNameGenerator);
        people.forEach(session::persist);
        ServiceCategory bikeServices = session.createSelectionQuery("from ServiceCategory sc " +
                        "where sc.name = :bikeServices", ServiceCategory.class)
                .setParameter("bikeServices", "Bicycles")
                .getSingleResult();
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

    }

}
