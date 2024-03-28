package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleWorkTaskSuitability;
import com.futuredyme.ServiceLayers.Dto.Generic.IdReferencedIntersectionTableDto;
import com.futuredyme.ServiceLayers.Dto.Utils.IntersectionTableDtoBuilder;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import com.futuredyme.Data.Generic.Roles.AvailabilityCode;
import com.futuredyme.Data.Generic.Roles.Party.*;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanRepository;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.ServiceLayers.Dto.Generic.NewProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.ProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskCompetencyDto;
import com.futuredyme.ServiceLayers.Dto.Workshop.ProviderAvailabilityDto;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Dto.Utils.GraphFunctions;
import com.futuredyme.ServiceLayers.Specifications.AssetRoleWorkTaskSuitabilitySpec;
import com.futuredyme.ServiceLayers.Specifications.WorkTaskCompetencySpec;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProviderRoleService {

    private final SessionFactory sessionFactory;

    private final ProviderRoleRepository providerRoleRepository;
    private final ProviderAvailabilityRepository providerAvailabilityRepository;
    private final CycleSubspanRepository cycleSubspanRepository;
    private final WorkTaskCompetencyRepository workTaskCompetencyRepository;
    private final PartyRepository partyRepository;

    private final PersonRepository personRepository;
    private final PersonService personService;
    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final IntersectionTableDtoBuilder<ProviderRole, Long, WorkTaskCompetency, WorkTaskCompetencyDto> intersectionTableDtoBuilder = new IntersectionTableDtoBuilder<>();

    public ProviderRoleService(SessionFactory sessionFactory, ProviderRoleRepository providerRoleRepository,
                               ProviderAvailabilityRepository providerAvailabilityRepository,
                               CycleSubspanRepository cycleSubspanRepository,
                               WorkTaskCompetencyRepository workTaskCompetencyRepository,
                               PartyRepository partyRepository,
                               PersonRepository personRepository, PersonService personService,
                               KnowledgeDomainRepository knowledgeDomainRepository,
                               WorkTaskTypeRepository workTaskTypeRepository) {
        this.sessionFactory = sessionFactory;
        this.providerRoleRepository = providerRoleRepository;
        this.providerAvailabilityRepository = providerAvailabilityRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.workTaskCompetencyRepository = workTaskCompetencyRepository;
        this.partyRepository = partyRepository;
        this.personRepository = personRepository;
        this.personService = personService;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @Transactional
    public List<ProviderRoleDto> getAllTeachers() {
        try (Session session = sessionFactory.openSession()) {
            Party party = session.createSelectionQuery("from Party p where p.id = :id", Party.class)
                    .setParameter("id", 2L)
                    .uniqueResult();
            System.out.println(party);
        }

        Optional<Party> isItThere = partyRepository.findById(2L);
        Optional<Person> isItThereYet = personRepository.findById(2L);
//        List<ProviderRole> providerRoleList = providerRoleRepository.findByName("Teacher");
        List<ProviderRole> byNameLike = providerRoleRepository.findByNameLike("%Teacher%");
        return byNameLike.stream().map(ProviderRoleDto::extract).toList();

    }

    @Transactional
    public List<ProviderAvailabilityDto> getProviderAvailability(Long teacherId) {
        List<ProviderAvailability> providerAvailabilitiesFromProviderRoleId = providerAvailabilityRepository.findProviderAvailabilitiesByProviderRole_Id(teacherId);
        return providerAvailabilitiesFromProviderRoleId.stream().map(ProviderAvailabilityDto::extract).toList();

    }

    @Transactional(rollbackForClassName = "RuntimeException.class")
    public List<ProviderAvailabilityDto> putProviderAvailabilities(List<ProviderAvailabilityDto> providerAvailabilityDtoList) {


            try {

                boolean change = false;
                Map<Long, List<ProviderAvailabilityDto>> roleIdDtoListMap = providerAvailabilityDtoList.stream().collect(Collectors.groupingBy(ProviderAvailabilityDto::providerRoleId));
                List<ProviderRole> providerRolesFromIdSet = providerRoleRepository.findAllById(roleIdDtoListMap.keySet());

                Map<Long, ProviderRole> idToRoleMap = providerRolesFromIdSet.stream().collect(Collectors.toMap(
                        Role::getId,
                        role -> role
                ));

                Set<Long> cycleSubspanIdSet = providerAvailabilityDtoList.stream().map(providerAvailabilityDto -> providerAvailabilityDto.cycleSubspanDto().id()).collect(Collectors.toSet());

                Map<Long, CycleSubspan> idToCycleSubspanMap = cycleSubspanRepository.findAllById(cycleSubspanIdSet).stream().collect(Collectors.toMap(
                        CycleSubspan::getId,
                        cs -> cs
                ));

                List<ProviderAvailability> providerAvailabilitiesFromProviderRoleIdSet = providerAvailabilityRepository.findByProviderRole_IdIn(roleIdDtoListMap.keySet());
                Map<Long, List<ProviderAvailability>> providerRoleListMap = providerAvailabilitiesFromProviderRoleIdSet.stream().collect(Collectors.groupingBy(providerAvailability -> providerAvailability.getProviderRole().getId()));
                List<ProviderAvailability> toPersist = new ArrayList<>();
                for (Long integer : roleIdDtoListMap.keySet()) {
                    ProviderRole providerRole = idToRoleMap.get(integer);
                    List<ProviderAvailability> providerAvailabilities = providerRoleListMap.get(integer);
                    if (providerAvailabilities == null)
                        providerAvailabilities = new ArrayList<>();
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

                providerAvailabilityRepository.saveAllAndFlush(toPersist);

                return providerAvailabilityDtoList;
            } catch (Exception e) {
                System.out.println(e.getMessage());
            throw new RuntimeException(e);

            }


    }

    @Transactional(rollbackForClassName = "RuntimeException.class")
    public List<ProviderRoleDto> patchProviderRoles(List<ProviderRoleDto> providerRoleDtos) {


            try {
                Set<Long> idSet = providerRoleDtos.stream().map(ProviderRoleDto::id).collect(Collectors.toSet());
                Map<Long, ProviderRole> providerRoleMap = providerRoleRepository.findAllById(idSet).stream().collect(Collectors.toMap(
                        Role::getId,
                        Function.identity()
                ));
                Set<Long> workTaskCompetencyIds = providerRoleDtos.stream().map(ProviderRoleDto::workTaskCompetencyDtoList).flatMap(List::stream).map(WorkTaskCompetencyDto::id).collect(Collectors.toSet());
                Map<Long, WorkTaskCompetency> idToCompetencyMap = workTaskCompetencyRepository.findAllById(workTaskCompetencyIds)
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
                workTaskCompetencyRepository.flush();

                return providerRoleMap.values().stream().map(ProviderRoleDto::extract).toList();

            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw new RuntimeException(e);
            }



    }


    private void updateProviderRole(ProviderRole providerRole, ProviderRoleDto providerRoleDto) {
        if (!providerRoleDto.knowledgeDomainId().equals(providerRole.getKnowledgeDomain().getId())) {
            System.out.println("Need to update knowledge domain");
        }
        if (!providerRoleDto.partyName().equals(providerRole.getParty().getName())) {
            System.out.println("Need to update name");
        }
    }

    @Transactional(rollbackForClassName = "RuntimeException.class")
    public ProviderRoleDto createTeacher(NewProviderRoleDto providerRoleDto) {

            try {
                Party party = null;

                if (providerRoleDto.partyId() != null && providerRoleDto.partyId() < GraphFunctions.TRANSIENT_NODE_OFFSET) {
                    Long partyId = providerRoleDto.partyId();
                    Optional<Party> byId = partyRepository.findById(partyId);
                    party = byId.orElseThrow();
                } else {
                    party = personService.createNewPerson(providerRoleDto.firstName(), providerRoleDto.lastName());
                }

                Optional<KnowledgeDomain> byId = knowledgeDomainRepository.findById(providerRoleDto.knowledgeDomain().id());
                KnowledgeDomain knowledgeDomain = byId.orElseThrow();
                ProviderRole providerRole = new ProviderRole(knowledgeDomain, party)
                        .setName(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_NAME);
                providerRoleRepository.save(providerRole);
                List<WorkTaskType> allWorkTaskTypes = workTaskTypeRepository.findAll();
                List<WorkTaskCompetency> workTaskCompetencyList = allWorkTaskTypes.stream().map(spt -> new WorkTaskCompetency(providerRole).setCompetencyRating(0F).setWorkTaskType(spt)).toList();
                providerRole.getWorkTaskCompetencies().addAll(workTaskCompetencyList);

                workTaskCompetencyRepository.saveAll(workTaskCompetencyList);
                List<ProviderAvailability> providerAvailabilityList = cycleSubspanRepository.findAll().stream().map(cs -> new ProviderAvailability(providerRole, cs, AvailabilityCode.FALSE)).toList();
                providerAvailabilityRepository.saveAllAndFlush(providerAvailabilityList);


                return ProviderRoleDto.extract(providerRole);
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw new RuntimeException(e);
            }

    }

    public IdReferencedIntersectionTableDto<Long, WorkTaskCompetencyDto> getWorkTaskCompetenciesByIntersection(List<Long> providerRoleIds, List<Long> workTaskTypeIds) {
        Specification<WorkTaskCompetency> spec = Specification.where(null);
        spec = spec.and(WorkTaskCompetencySpec.hasProviderRoleIdIn(new HashSet<>((providerRoleIds))))
                .and(WorkTaskCompetencySpec.hasWorkTaskTypeIdIn(new HashSet<>(workTaskTypeIds)));
        List<WorkTaskCompetency> all = workTaskCompetencyRepository.findAll(spec);

        Map<ProviderRole, List<WorkTaskCompetency>> collect = all.stream()
                .collect(Collectors.groupingBy(WorkTaskCompetency::getProviderRole))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue()
                                .stream()
                                .sorted(Comparator.comparingInt(workTaskCompetency -> workTaskTypeIds.indexOf(workTaskCompetency.getWorkTaskType().getId())))
                                .toList()
                ));

        return intersectionTableDtoBuilder.buildTable(collect);
    }
}
