package com.futuredyme.Sandbox.CycleWorkshopGenerators;


import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Schema.Builder;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.Sandbox.Utils;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants.BRONZE_BICYCLE_SERVICE;


@Component
public class RmWorkshopGenerator implements Consumer<Session> {


    private final Map<KnowledgeLevel, ServiceProductType> bikeServiceTypes = new HashMap<>();
    private final Map<KnowledgeLevel, ServiceProductType> eBikeServiceTypes = new HashMap<>();
    private KnowledgeDomain pedalBikes;
    private ServiceCategory bikeServices;
    private KnowledgeLevel bronze;
    private KnowledgeLevel silver;
    private KnowledgeLevel gold;
    private KnowledgeDomain electricBikes;
    private Map<KnowledgeLevel, String> knowledgeLevelStringMap;

    @Override
    public void accept(Session session) {
        Random random = new Random();

        initWorkshopContext(session);

        List<ProviderRole> providerRoles = initProviderRoles(session);

        initServiceTypes(session, pedalBikes);
        initServiceTypes(session, electricBikes);


        initSchemas(session, bikeServiceTypes.values().stream().sorted(Comparator.comparingInt(spt -> spt.getKnowledgeLevel().getLevelOrdinal())).toList());
        initSchemas(session, eBikeServiceTypes.values().stream().sorted(Comparator.comparingInt(spt -> spt.getKnowledgeLevel().getLevelOrdinal())).toList());

        for (ProviderRole pr : providerRoles) {
            Collection<ServiceProductType> bikeServiceTypes = pr.getKnowledgeDomain().equals(electricBikes) ? this.eBikeServiceTypes.values() : this.bikeServiceTypes.values();
            int nextInt = random.nextInt(1, 10);
            for (ServiceProductType value : bikeServiceTypes) {
                if (nextInt > 0 || pr.getKnowledgeDomain().equals(electricBikes)) {
                    ServiceCompetency serviceCompetency = new ServiceCompetency(pr)
                            .setCompetencyRating(random.nextFloat(1, 10))
                            .setServiceProductType(value);
                    session.persist(serviceCompetency);
                }
                nextInt = nextInt - 3;
            }
            if (pr.getKnowledgeDomain().equals(electricBikes)) {
                nextInt = random.nextInt(1,10);
                for (ServiceProductType value : this.bikeServiceTypes.values()) {
                    if (nextInt > 0) {
                        ServiceCompetency serviceCompetency = new ServiceCompetency(pr)
                                .setCompetencyRating(random.nextFloat(1, 10))
                                .setServiceProductType(value);
                        session.persist(serviceCompetency);
                    }
                    nextInt = nextInt - 3;
                }
            }
        }

    }

    private void initWorkshopContext(Session session) {
        bikeServices = initServiceCategory(session);

        pedalBikes = new KnowledgeDomain(WorkshopConstants.PEDAL_BIKES, bikeServices);
        session.persist(pedalBikes);
        electricBikes = new KnowledgeDomain(WorkshopConstants.ELECTRIC_BIKES, bikeServices);
        session.persist(electricBikes);

        bronze = new KnowledgeLevel(WorkshopConstants.BRONZE, bikeServices, 1);
        session.persist(bronze);
        silver = new KnowledgeLevel(WorkshopConstants.SILVER, bikeServices, 2);
        session.persist(silver);
        gold = new KnowledgeLevel(WorkshopConstants.GOLD, bikeServices, 3);
        session.persist(gold);

        knowledgeLevelStringMap = Map.of(
                bronze, BRONZE_BICYCLE_SERVICE,
                silver, WorkshopConstants.SILVER_BICYCLE_SERVICE,
                gold, WorkshopConstants.GOLD_BICYCLE_SERVICE
        );
    }

    @NotNull
    private List<ProviderRole> initProviderRoles(Session session) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator(session);
        List<Person> people = Utils.generatePersons(10, randomNameGenerator);
        people.forEach(session::persist);

        List<ProviderRole> providerRoles = people.stream()
                .map(person -> new ProviderRole(pedalBikes, person).setName("Mechanic - " + person.getPersonalAndFamilyNames()))
                .collect(Collectors.toCollection(ArrayList::new));
        Party party = providerRoles.get(providerRoles.size() - 1).getParty();
        providerRoles.remove(providerRoles.size()-1);
        ProviderRole providerRoleEBikes = new ProviderRole(electricBikes, party).setName("eBike Mechanic - " + party.getName());
        providerRoles.add(providerRoleEBikes);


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
        return providerRoles;
    }

    private void initServiceTypes(Session session, KnowledgeDomain knowledgeDomain) {
        OutcomeBasedValidation completedService = new OutcomeBasedValidation();
        completedService.setName(WorkshopConstants.COMPLETED_SERVICE);


        ServiceProductType.Builder builder = new ServiceProductType.Builder()
                .setDeliveryValidationType(completedService)
                .setKnowledgeDomain(knowledgeDomain)
                .setServiceCategory(bikeServices);



        knowledgeLevelStringMap.forEach((kl, string) -> {
            ServiceProductType serviceType = builder
                    .setName(string)
                    .setKnowledgeLevel(kl)
                    .build();
            if (knowledgeDomain.equals(pedalBikes)) {
                bikeServiceTypes.put(kl, serviceType);
            } else {
                eBikeServiceTypes.put(kl, serviceType);
            }
            session.persist(serviceType);
        });


    }

    @NotNull
    private void initSchemas(Session session, Collection<ServiceProductType> serviceProductTypes) {
        List<Integer> integerList = List.of(3, 8, 12);
        int index = 0;
        for (ServiceProductType serviceProductType : serviceProductTypes) {
            String schemaName = knowledgeLevelStringMap.get(serviceProductType.getKnowledgeLevel());
            schemaName = serviceProductType.getKnowledgeDomain().equals(electricBikes) ? schemaName + " - " + WorkshopConstants.ELECTRIC_BIKES
                    : schemaName;
            ServiceProductSeriesSchema schema = new Builder(serviceProductType)
                    .setAllocationType(AllocationType.INDEPENDENT)
                    .setLessonBandwidth(1)
                    .setTeachersPerStudentBox(1F)
                    .setLessonTokens(List.of(integerList.get(index)))
                    .build();
            schema.setName(schemaName);
            index++;
            session.persist(schema);
        }

    }

    private ServiceCategory initServiceCategory(Session session) {
        ServiceCategory bikeServices = new ServiceCategory.Builder()
                .setName(WorkshopConstants.BICYCLES)
                .setKnowledgeDomainDescriptor(WorkshopConstants.EXPERTISE_TYPE)
                .setKnowledgeLevelDescriptor(WorkshopConstants.MASTERY)
                .build();
        session.persist(bikeServices);
        return bikeServices;
    }

}
