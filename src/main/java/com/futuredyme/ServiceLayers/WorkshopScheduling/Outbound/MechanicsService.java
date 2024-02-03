package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Roles.*;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants;
import com.futuredyme.ServiceLayers.ServiceCompetencyDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.NewProviderRoleDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ProviderAvailabilityDto;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ProviderRoleDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MechanicsService {

    private final SessionFactory sessionFactory;

    public MechanicsService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ProviderRoleDto> getAllMechanics() {
        try (Session session = sessionFactory.openSession()) {
            List<ProviderRole> providerRoleList = HibernateQuery.findProviderRolesByName(session, "Mechanic");
            List<ProviderRoleDto> list = providerRoleList.stream().map(ProviderRoleDto::extract).toList();
            return list;
        }
    }


    public List<ProviderAvailabilityDto> getProviderAvailability(Integer mechanicId) {
        try (Session session = sessionFactory.openSession()) {
            List<ProviderAvailability> providerAvailabilitiesFromProviderRoleId = HibernateQuery.findProviderAvailabilitiesFromProviderRoleId(session, mechanicId);
            return providerAvailabilitiesFromProviderRoleId.stream().map(ProviderAvailabilityDto::extract).toList();
        }
    }

    public List<ProviderAvailabilityDto> putProviderAvailabilities(List<ProviderAvailabilityDto> providerAvailabilityDtoList) {
        try {
            Transaction tx = null;
            Session session = sessionFactory.openSession();
            try {
                tx = session.beginTransaction();
                boolean change = false;
                Map<Integer, List<ProviderAvailabilityDto>> roleIdDtoListMap = providerAvailabilityDtoList.stream().collect(Collectors.groupingBy(ProviderAvailabilityDto::providerRoleId));
                List<ProviderRole> providerRolesFromIdSet = HibernateQuery.findProviderRolesFromIdSet(session, roleIdDtoListMap.keySet());
                Map<Integer, ProviderRole> idToRoleMap = providerRolesFromIdSet.stream().collect(Collectors.toMap(
                        Role::getId,
                        role -> role
                ));

                Set<Integer> cycleSubspanIdSet = providerAvailabilityDtoList.stream().map(providerAvailabilityDto -> providerAvailabilityDto.cycleSubspanDto().id()).collect(Collectors.toSet());
                Map<Integer, CycleSubspan> idToCycleSubspanMap = HibernateQuery.findCycleSubspansByIdSet(session, cycleSubspanIdSet).stream().collect(Collectors.toMap(
                        CycleSubspan::getId,
                        cs -> cs
                ));
                List<ProviderAvailability> providerAvailabilitiesFromProviderRoleIdSet = HibernateQuery.findProviderAvailabilitiesFromProviderRoleIdSet(session, roleIdDtoListMap.keySet());
                Map<Integer, List<ProviderAvailability>> providerRoleListMap = providerAvailabilitiesFromProviderRoleIdSet.stream().collect(Collectors.groupingBy(providerAvailability -> providerAvailability.getProviderRole().getId()));
                List<ProviderAvailability> toRemove = new ArrayList<>();
                List<ProviderAvailability> toPersist = new ArrayList<>();
                for (Integer integer : roleIdDtoListMap.keySet()) {
                    ProviderRole providerRole = idToRoleMap.get(integer);
                    List<ProviderAvailability> providerAvailabilities = providerRoleListMap.get(integer);
                    if (providerAvailabilities == null)
                        providerAvailabilities = new ArrayList<>();
                    HashSet<ProviderAvailability> staleAvailabilities = new HashSet<>(providerAvailabilities);
                    List<ProviderAvailabilityDto> providerAvailabilityDtos = roleIdDtoListMap.get(integer);
                    Map<Integer, ProviderAvailability> cycleSubspanIdToAvailabilityMap = providerAvailabilities.stream().collect(Collectors.toMap(
                            providerAvailability -> providerAvailability.getCycleSubspan().getId(),
                            providerAvailability -> providerAvailability
                    ));


                    for (ProviderAvailabilityDto providerAvailabilityDto : providerAvailabilityDtos) {
                        Integer cycleSubspanId = providerAvailabilityDto.cycleSubspanDto().id();
                        if (!cycleSubspanIdToAvailabilityMap.containsKey(cycleSubspanId)) {
                            CycleSubspan cycleSubspan = idToCycleSubspanMap.get(cycleSubspanId);
                            toPersist.add(new ProviderAvailability(
                                    providerRole,
                                    cycleSubspan,
                                    AvailabilityCode.values()[providerAvailabilityDto.availabilityCode()]
                            ));
                            change = true;
                        } else {
                            ProviderAvailability providerAvailability = cycleSubspanIdToAvailabilityMap.get(cycleSubspanId);
                            boolean nextChange = providerAvailability.setAvailabilityCode(AvailabilityCode.values()[providerAvailabilityDto.availabilityCode()]);
                            change = change || nextChange;
                        }
                    }



                }
                toPersist.forEach(session::persist);
                session.flush();
                tx.commit();
                return providerAvailabilityDtoList;
            } catch (Exception e) {
                if (tx != null && tx.isActive())
                    tx.rollback();
            }
            finally {
                session.close();
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return new ArrayList<>();
    }

    public List<ProviderRoleDto> patchProviderRoles(List<ProviderRoleDto> providerRoleDtos) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Set<Integer> integerSet = providerRoleDtos.stream().map(ProviderRoleDto::id).collect(Collectors.toSet());
                Map<Integer, ProviderRole> providerRoleMap = HibernateQuery.findProviderRolesFromIdSet(session, integerSet).stream().collect(Collectors.toMap(
                        Role::getId,
                        Function.identity()
                ));
                Set<Long> collect = providerRoleDtos.stream().map(ProviderRoleDto::serviceCompetencyDtoList).flatMap(List::stream).map(ServiceCompetencyDto::id).collect(Collectors.toSet());
                Map<Long, ServiceCompetency> idToCompetencyMap = HibernateQuery.findServiceCompetenciesByIdSet(session, collect)
                        .stream()
                        .collect(Collectors.toMap(
                                ServiceCompetency::getId,
                                serviceCompetency -> serviceCompetency
                        ));
                for (ProviderRoleDto providerRoleDto : providerRoleDtos) {
                    ProviderRole providerRole = providerRoleMap.get(providerRoleDto.id());
                    this.updateProviderRole(providerRole, providerRoleDto);
                    List<ServiceCompetencyDto> serviceCompetencyDtos = providerRoleDto.serviceCompetencyDtoList();
                    for (ServiceCompetencyDto serviceCompetencyDto : serviceCompetencyDtos) {
                        ServiceCompetency serviceCompetency = idToCompetencyMap.get(serviceCompetencyDto.id());
                        serviceCompetency.setCompetencyRating(serviceCompetencyDto.competencyRating());

                    }
                }
                session.flush();
                transaction.commit();
                return providerRoleMap.values().stream().map(ProviderRoleDto::extract).toList();

            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                    return providerRoleDtos;
                }
            }

        }

                    return providerRoleDtos;
    }



    private void updateProviderRole(ProviderRole providerRole, ProviderRoleDto providerRoleDto) {
        if (!providerRoleDto.knowledgeDomainId().equals(providerRole.getKnowledgeDomain().getId())) {
            System.out.println("Need to update knowledge domain");
        }
        if (!providerRoleDto.partyName().equals(providerRole.getParty().getName())) {
            System.out.println("Need to update name");
        }
    }

    public ProviderRoleDto createMechanic(NewProviderRoleDto providerRoleDto) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Party party = null;

                if (providerRoleDto.partyId() != null) {
                Integer partyId = Math.toIntExact((providerRoleDto.partyId()));
                    party = HibernateQuery.findPartyById(session, partyId);
                    if (party == null) throw new IllegalArgumentException("Party not found by Id");
                } else {
                    party = HibernateQuery.createNewPerson(session, providerRoleDto.firstName(), providerRoleDto.lastName());
                }

                KnowledgeDomain knowledgeDomain = null;
                knowledgeDomain = HibernateQuery.findKnowledgeDomainById(session, providerRoleDto.knowledgeDomain().id());
                ProviderRole providerRole = new ProviderRole(knowledgeDomain, party)
                        .setName(WorkshopConstants.MECHANIC);
                session.persist(providerRole);
                List<ServiceProductType> allServiceProductTypes = HibernateQuery.findAllServiceProductTypes(session);
                List<ServiceCompetency> serviceCompetencyList = allServiceProductTypes.stream().map(spt -> new ServiceCompetency(providerRole).setCompetencyRating(0F).setServiceProductType(spt)).toList();
                providerRole.getServiceCompetencies().addAll(serviceCompetencyList);
                serviceCompetencyList.forEach(session::persist);
                HibernateQuery.findAllCycleSubspans(session, 1).stream().map(cs -> new ProviderAvailability(providerRole, cs, AvailabilityCode.FALSE)).forEach(session::persist);

                session.flush();
                transaction.commit();
                return ProviderRoleDto.extract(providerRole);
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
            }
        }
        return null;
    }
}
