package com.futuredyme.ServiceLayers.Services.Workshop;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.*;
import com.futuredyme.Data.Generic.Roles.Party.ProviderAvailability;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRole;
import com.futuredyme.Data.Generic.Roles.Party.Role;
import com.futuredyme.Data.Generic.Roles.Party.WorkTaskCompetency;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskCompetencyDto;
import com.futuredyme.ServiceLayers.Dto.Generic.NewProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Workshop.ProviderAvailabilityDto;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Dto.Generic.ProviderRoleDto;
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
            List<ProviderRole> providerRoleList = Find.findProviderRolesByName(session, "Mechanic");
            List<ProviderRoleDto> list = providerRoleList.stream().map(ProviderRoleDto::extract).toList();
            return list;
        }
    }


    public List<ProviderAvailabilityDto> getProviderAvailability(Integer mechanicId) {
        try (Session session = sessionFactory.openSession()) {
            List<ProviderAvailability> providerAvailabilitiesFromProviderRoleId = Find.findProviderAvailabilitiesFromProviderRoleId(session, mechanicId);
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
                Map<Long, List<ProviderAvailabilityDto>> roleIdDtoListMap = providerAvailabilityDtoList.stream().collect(Collectors.groupingBy(ProviderAvailabilityDto::providerRoleId));
                List<ProviderRole> providerRolesFromIdSet = Find.findProviderRolesFromIdSet(session, roleIdDtoListMap.keySet());
                Map<Long, ProviderRole> idToRoleMap = providerRolesFromIdSet.stream().collect(Collectors.toMap(
                        Role::getId,
                        role -> role
                ));

                Set<Long> cycleSubspanIdSet = providerAvailabilityDtoList.stream().map(providerAvailabilityDto -> providerAvailabilityDto.cycleSubspanDto().id()).collect(Collectors.toSet());
                Map<Long, CycleSubspan> idToCycleSubspanMap = Find.findCycleSubspansByIdSet(session, cycleSubspanIdSet).stream().collect(Collectors.toMap(
                        CycleSubspan::getId,
                        cs -> cs
                ));
                List<ProviderAvailability> providerAvailabilitiesFromProviderRoleIdSet = Find.findProviderAvailabilitiesFromProviderRoleIdSet(session, roleIdDtoListMap.keySet());
                Map<Long, List<ProviderAvailability>> providerRoleListMap = providerAvailabilitiesFromProviderRoleIdSet.stream().collect(Collectors.groupingBy(providerAvailability -> providerAvailability.getProviderRole().getId()));
                List<ProviderAvailability> toRemove = new ArrayList<>();
                List<ProviderAvailability> toPersist = new ArrayList<>();
                for (Long integer : roleIdDtoListMap.keySet()) {
                    ProviderRole providerRole = idToRoleMap.get(integer);
                    List<ProviderAvailability> providerAvailabilities = providerRoleListMap.get(integer);
                    if (providerAvailabilities == null)
                        providerAvailabilities = new ArrayList<>();
                    HashSet<ProviderAvailability> staleAvailabilities = new HashSet<>(providerAvailabilities);
                    List<ProviderAvailabilityDto> providerAvailabilityDtos = roleIdDtoListMap.get(integer);
                    Map<Long, ProviderAvailability> cycleSubspanIdToAvailabilityMap = providerAvailabilities.stream().collect(Collectors.toMap(
                            providerAvailability -> providerAvailability.getCycleSubspan().getId(),
                            providerAvailability -> providerAvailability
                    ));


                    for (ProviderAvailabilityDto providerAvailabilityDto : providerAvailabilityDtos) {
                        Long cycleSubspanId = providerAvailabilityDto.cycleSubspanDto().id();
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
                Set<Long> integerSet = providerRoleDtos.stream().map(ProviderRoleDto::id).collect(Collectors.toSet());
                Map<Long, ProviderRole> providerRoleMap = Find.findProviderRolesFromIdSet(session, integerSet).stream().collect(Collectors.toMap(
                        Role::getId,
                        Function.identity()
                ));
                Set<Long> collect = providerRoleDtos.stream().map(ProviderRoleDto::workTaskCompetencyDtoList).flatMap(List::stream).map(WorkTaskCompetencyDto::id).collect(Collectors.toSet());
                Map<Long, WorkTaskCompetency> idToCompetencyMap = Find.findServiceCompetenciesByIdSet(session, collect)
                        .stream()
                        .collect(Collectors.toMap(
                                WorkTaskCompetency::getId,
                                serviceCompetency -> serviceCompetency
                        ));
                for (ProviderRoleDto providerRoleDto : providerRoleDtos) {
                    ProviderRole providerRole = providerRoleMap.get(providerRoleDto.id());
                    this.updateProviderRole(providerRole, providerRoleDto);
                    List<WorkTaskCompetencyDto> workTaskCompetencyDtos = providerRoleDto.workTaskCompetencyDtoList();
                    for (WorkTaskCompetencyDto workTaskCompetencyDto : workTaskCompetencyDtos) {
                        WorkTaskCompetency workTaskCompetency = idToCompetencyMap.get(workTaskCompetencyDto.id());
                        workTaskCompetency.setCompetencyRating(workTaskCompetencyDto.competencyRating());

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
                    party = Find.findPartyById(session, partyId);
                    if (party == null) throw new IllegalArgumentException("Party not found by Id");
                } else {
                    party = Find.createNewPerson(session, providerRoleDto.firstName(), providerRoleDto.lastName());
                }

                KnowledgeDomain knowledgeDomain = null;
                knowledgeDomain = Find.findKnowledgeDomainById(session, providerRoleDto.knowledgeDomain().id());
                ProviderRole providerRole = new ProviderRole(knowledgeDomain, party)
                        .setName(WorkshopConstants.MECHANIC);
                session.persist(providerRole);
                List<WorkTaskType> allWorkTaskTypes = Find.findAllWorkTaskTypes(session);
                List<WorkTaskCompetency> workTaskCompetencyList = allWorkTaskTypes.stream().map(spt -> new WorkTaskCompetency(providerRole).setCompetencyRating(0F).setWorkTaskType(spt)).toList();
                providerRole.getWorkTaskCompetencies().addAll(workTaskCompetencyList);
                workTaskCompetencyList.forEach(session::persist);
                Find.findAllCycleSubspans(session, 1L).stream().map(cs -> new ProviderAvailability(providerRole, cs, AvailabilityCode.FALSE)).forEach(session::persist);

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
