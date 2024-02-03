package com.futuredyme.Sandbox.CycleWorkshopGenerators;


import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.Roles.AvailabilityCode;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.GenericData.ServiceScheduling.Schema.Builder;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.Validation.OutcomeBasedValidation;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Sandbox.Utils;
import org.hibernate.Session;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants.*;
import static com.futuredyme.Sandbox.CycleWorkshopGenerators.MechanicData.*;


@Component
@Profile("init")
public class RmWorkshopGenerator implements Consumer<Session> {


    private KnowledgeDomain pedalBikes;
    private ServiceCategory bikeServices;
    private KnowledgeDomain electricBikes;
    private KnowledgeLevel knowledgeLevelQualified;
    private List<ServiceProductType> serviceProductTypes;

    @Override
    public void accept(Session session) {
        Random random = new Random();

        initWorkshopContext(session);

        initServiceTypes(session);


        List<ProviderRole> providerRoles = initProviderRoles(session);

        initSchemas(session);




    }

    private void initWorkshopContext(Session session) {
        bikeServices = initServiceCategory(session);

        pedalBikes = new KnowledgeDomain(WorkshopConstants.PEDAL_BIKES, bikeServices);
        session.persist(pedalBikes);
        electricBikes = new KnowledgeDomain(WorkshopConstants.ELECTRIC_BIKES, bikeServices);
        session.persist(electricBikes);

        knowledgeLevelQualified = new KnowledgeLevel(QUALIFIED, bikeServices, 1);
        new KnowledgeLevel(TRAINEE, bikeServices, 0);



    }

    @NotNull
    private List<ProviderRole> initProviderRoles(Session session) {
        List<ProviderRole> providerRoles = new ArrayList<>();

        for (int i = 0; i < 6; i++) {
            Person newPerson = getNewPerson(session, NAMES_LIST.get(i));
            KnowledgeDomain knowledgeDomain = i == 1 ? electricBikes : pedalBikes;
            ProviderRole providerRole = new ProviderRole(knowledgeDomain, newPerson).setName(MECHANIC);
            providerRoles.add(providerRole);
            List<ServiceCompetency> serviceCompetencies = new ArrayList<>();
            int skillIndex = 0;
            List<Integer> integers = SKILLS_LIST.get(i);
            for (ServiceProductType serviceProductType : serviceProductTypes) {
                serviceCompetencies.add(
                        new ServiceCompetency(providerRole)
                                .setServiceProductType(serviceProductType)
                                .setCompetencyRating((float) integers.get(skillIndex))
                );
                skillIndex++;
            }
            serviceCompetencies.forEach(session::persist);
        }



        providerRoles.forEach(session::persist);
        RootGraph<CycleSubspan> entityGraph = session.createEntityGraph(CycleSubspan.class, CycleSubspan.GRAPH);
        List<CycleSubspan> cycleSubspans = session.createSelectionQuery("from CycleSubspan cs ", CycleSubspan.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();
        List<CycleSubspan> list = cycleSubspans.stream().filter(cycleSubspan -> cycleSubspan.getStartTime().isAfter(LocalTime.of(8, 55)) && cycleSubspan.getEndTime().isBefore(LocalTime.of(17, 35))).toList();
        Map<DayOfWeek, LinkedHashSet<CycleSubspan>> cycleSubspansGroupedByDay = new HashMap<>();
        list.forEach(cycleSubspan -> {
            Set<CycleSubspan> cycleSubspanSet = cycleSubspansGroupedByDay.computeIfAbsent(cycleSubspan.getDayOfWeek(), k -> new LinkedHashSet<>());
            cycleSubspanSet.add(cycleSubspan);
        });
        List<LinkedHashSet<CycleSubspan>> lists = new ArrayList<>(cycleSubspansGroupedByDay.values());

        lists.sort(Comparator.comparing(list1 -> list1.stream().findFirst().orElseThrow()));
        int providerIndex = 0;
        for (ProviderRole providerRole : providerRoles) {
            HashSet<CycleSubspan> allCycleSubspans = new HashSet<>(list);
            List<Boolean> booleans = AVAILABILITY_LIST.get(providerIndex);
            List<ProviderAvailability> providerAvailabilities = new ArrayList<>();
            int dayIndex = 0;
            for (LinkedHashSet<CycleSubspan> dayList : lists) {
                if (booleans.get(dayIndex)) {
                    for (CycleSubspan cycleSubspan : dayList) {
                        providerAvailabilities.add(new ProviderAvailability(providerRole, cycleSubspan, AvailabilityCode.TRUE));
                    }
                    allCycleSubspans.removeAll(dayList);
                }
                dayIndex++;
            }
            providerAvailabilities.sort((avail1, avail2) -> {
                if (avail1.equals(avail2)) return 0;
                ProviderRole providerPartyRole = avail1.getProviderRole();
                ProviderRole providerPartyRole1 = avail2.getProviderRole();
                if (!providerPartyRole.equals(providerPartyRole1)) return providerPartyRole.getId().compareTo(providerPartyRole1.getId());
                else return avail1.getCycleSubspan().compareTo(avail2.getCycleSubspan());
            });
            allCycleSubspans.stream().map(cycleSubspan ->  new ProviderAvailability(providerRole, cycleSubspan, AvailabilityCode.FALSE)).forEach(providerAvailabilities::add);
            providerAvailabilities.forEach(session::persist);
            providerIndex++;
        }
        return providerRoles;
    }

    private void initServiceTypes(Session session) {
        OutcomeBasedValidation completedService = new OutcomeBasedValidation();
        completedService.setName(WorkshopConstants.COMPLETED_SERVICE);
        serviceProductTypes = new ArrayList<>();

        ServiceProductType.Builder builder = new ServiceProductType.Builder()
                .setDeliveryValidationType(completedService)
                .setKnowledgeDomain(pedalBikes)
                .setServiceCategory(bikeServices)
                .setKnowledgeLevel(knowledgeLevelQualified);

        List<String> pedalBikeStuff = List.of(
                BRONZE_SERVICE,
                SILVER_SERVICE,
                GOLD_SERVICE,
                GOLD_MTB_SERVICE,
                WHEEL_BUILD,
                WHEEL_TRUING,
                SHOOT_AND_LIST,
                BIKE_BUILD_NEW,
                BIKE_FITTING,
                BIKE_PACKING,
                R_BIKE_BUILD
        );
        for (String string : pedalBikeStuff) {
            ServiceProductType serviceProductType = builder.setName(string)
                    .build();
            serviceProductTypes.add(serviceProductType);
        }
        ServiceProductType eBikeMaintenance = builder.setKnowledgeDomain(electricBikes)
                .setName(EBIKE_MAINTENANCE)
                .build();
        serviceProductTypes.add(eBikeMaintenance);
        serviceProductTypes.forEach(session::persist);


    }

    @NotNull
    private void initSchemas(Session session) {
        List<Integer> integerList = List.of(3, 8, 12, 12, 4, 2, 4, 16, 8, 4, 16, 8);
        int index = 0;
        for (ServiceProductType serviceProductType : serviceProductTypes) {
            String schemaName = serviceProductType.getName();
            ServiceProductSeriesSchema schema = new Builder(serviceProductType)
                    .setAllocationType(AllocationType.INDEPENDENT)
                    .setProviderBandwidth(1)
                    .setUserToProviderRatio(1F)
                    .setDeliveryAllocation(List.of(integerList.get(index)))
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

    private Person getNewPerson(Session session, String nameString) {
        String[] strings = Utils.splitNames(nameString);
        Person person = new Person(strings[0], strings[1]);
        session.persist(person);
        return person;
    }

}
