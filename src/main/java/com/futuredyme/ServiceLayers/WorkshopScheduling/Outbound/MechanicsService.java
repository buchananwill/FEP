package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.GenericData.PhysicalEntities.Roles.AvailabilityCode;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.Role;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ProviderAvailabilityDto;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ProviderRoleDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

import java.util.*;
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

    public Integer putProviderAvailabilities(List<ProviderAvailabilityDto> providerAvailabilityDtoList) {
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
                return change ? 201 : 200;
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
        return 400;
    }
}
