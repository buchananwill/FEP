package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.Party.Provider.*;
import com.futuredyme.ServiceLayers.Services.Utils.IntersectionEntityHandler;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Data.Generic.Roles.AvailabilityCode;
import com.futuredyme.Data.Generic.Roles.Party.*;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanRepository;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.NewProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.ProviderRoleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.ProviderRoleAvailabilityDto;
import com.futuredyme.ServiceLayers.Specifications.WorkTaskCompetencySpec;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

@Service
public class ProviderRoleService {

    public static final long ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM = 1L;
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
    private final IntersectionEntityHandler<Party, Long, ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto, WorkTaskType, Long> suitabilityEntityHandler;
    private final ProviderRoleTypeRepository providerRoleTypeRepository;

    private final IntersectionEntityHandler<ProviderRole, Long, ProviderRoleAvailability, ProviderRoleAvailabilityDto, CycleSubspan, Long> availabilityEntityHandler;

    public ProviderRoleService(SessionFactory sessionFactory, ProviderRoleRepository providerRoleRepository,
                               ProviderAvailabilityRepository providerAvailabilityRepository,
                               CycleSubspanRepository cycleSubspanRepository,
                               WorkTaskCompetencyRepository workTaskCompetencyRepository,
                               PartyRepository partyRepository,
                               PersonRepository personRepository, PersonService personService,
                               KnowledgeDomainRepository knowledgeDomainRepository,
                               WorkTaskTypeRepository workTaskTypeRepository,
                               ProviderRoleTypeRepository providerRoleTypeRepository,
                               ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository) {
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
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        suitabilityEntityHandler = new IntersectionEntityHandler<>(
                partyRepository,
                workTaskTypeRepository,
                providerRoleTypeWorkTaskTypeSuitabilityRepository
        );
        availabilityEntityHandler = new IntersectionEntityHandler<>(
                providerRoleRepository,
                cycleSubspanRepository,
                providerAvailabilityRepository
        );
    }

    private Boolean cycleSubspanColumnAlignmentBiPredicate(CycleSubspan cycleSubspan, ProviderRoleAvailability providerRoleAvailability) {
        return providerRoleAvailability.getCycleSubspan().equals(cycleSubspan);
    }

    private Boolean workTaskTypeColumnAlignmentBiPredicate(WorkTaskType columnEntity, ProviderRoleTypeWorkTaskTypeSuitability cellEntity) {
        return cellEntity.getWorkTaskType().equals(columnEntity);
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
    public List<ProviderRoleAvailabilityDto> getProviderAvailability(Long teacherId) {
        List<ProviderRoleAvailability> providerAvailabilitiesFromProviderRoleId = providerAvailabilityRepository.findProviderAvailabilitiesByProviderRole_Id(teacherId);
        return providerAvailabilitiesFromProviderRoleId.stream().map(ProviderRoleAvailabilityDto::extract).toList();

    }

    @Transactional(rollbackForClassName = "RuntimeException.class")
    public List<ProviderRoleAvailabilityDto> putProviderAvailabilities(List<ProviderRoleAvailabilityDto> providerRoleAvailabilityDtoList) {


            try {
                Map<Boolean, List<ProviderRoleAvailabilityDto>> isExistingPartitionMap = providerRoleAvailabilityDtoList.stream().collect(Collectors.partitioningBy(dto -> dto.getId() < TRANSIENT_ID_OFFSET));
                Predicate<ProviderRoleAvailabilityDto> saveAvailabilityPredicate = ProviderRoleService::saveAvailabilityPredicate;

                BiFunction<CycleSubspan, ProviderRole, ProviderRoleAvailability> intersectionMapper = (cycleSubspan, providerRole) -> new ProviderRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.FALSE);
                return availabilityEntityHandler.getPatchedIntersectionEntityDtos(
                        isExistingPartitionMap,
                        saveAvailabilityPredicate,
                        intersectionMapper,
                        (dto, providerAvailability) -> providerAvailability.setAvailabilityCode(AvailabilityCode.values()[dto.availabilityCode()])
                );

//                boolean change = false;
//                Map<Long, List<ProviderRoleAvailabilityDto>> roleIdDtoListMap = providerRoleAvailabilityDtoList.stream().collect(Collectors.groupingBy(ProviderRoleAvailabilityDto::providerRoleId));
//                List<ProviderRole> providerRolesFromIdSet = providerRoleRepository.findAllById(roleIdDtoListMap.keySet());
//
//                Map<Long, ProviderRole> idToRoleMap = providerRolesFromIdSet.stream().collect(Collectors.toMap(
//                        Role::getId,
//                        role -> role
//                ));
//
//                Set<Long> cycleSubspanIdSet = providerRoleAvailabilityDtoList.stream().map(providerRoleAvailabilityDto -> providerRoleAvailabilityDto.cycleSubspanDto().id()).collect(Collectors.toSet());
//
//                Map<Long, CycleSubspan> idToCycleSubspanMap = cycleSubspanRepository.findAllById(cycleSubspanIdSet).stream().collect(Collectors.toMap(
//                        CycleSubspan::getId,
//                        cs -> cs
//                ));
//
//                List<ProviderRoleAvailability> providerAvailabilitiesFromProviderRoleIdSet = providerAvailabilityRepository.findByProviderRole_IdIn(roleIdDtoListMap.keySet());
//                Map<Long, List<ProviderRoleAvailability>> providerRoleListMap = providerAvailabilitiesFromProviderRoleIdSet.stream().collect(Collectors.groupingBy(providerAvailability -> providerAvailability.getProviderRole().getId()));
//                List<ProviderRoleAvailability> toPersist = new ArrayList<>();
//                for (Long integer : roleIdDtoListMap.keySet()) {
//                    ProviderRole providerRole = idToRoleMap.get(integer);
//                    List<ProviderRoleAvailability> providerAvailabilities = providerRoleListMap.get(integer);
//                    if (providerAvailabilities == null)
//                        providerAvailabilities = new ArrayList<>();
//                    List<ProviderRoleAvailabilityDto> providerRoleAvailabilityDtos = roleIdDtoListMap.get(integer);
//                    Map<Long, ProviderRoleAvailability> cycleSubspanIdToAvailabilityMap = providerAvailabilities.stream().collect(Collectors.toMap(
//                            providerAvailability -> providerAvailability.getCycleSubspan().getId(),
//                            providerAvailability -> providerAvailability
//                    ));
//
//
//                    for (ProviderRoleAvailabilityDto providerRoleAvailabilityDto : providerRoleAvailabilityDtos) {
//                        Long cycleSubspanId = providerRoleAvailabilityDto.cycleSubspanDto().id();
//                        if (!cycleSubspanIdToAvailabilityMap.containsKey(cycleSubspanId)) {
//                            CycleSubspan cycleSubspan = idToCycleSubspanMap.get(cycleSubspanId);
//                            toPersist.add(new ProviderRoleAvailability(
//                                    providerRole,
//                                    cycleSubspan,
//                                    AvailabilityCode.values()[providerRoleAvailabilityDto.availabilityCode()]
//                            ));
//                            change = true;
//                        } else {
//                            ProviderRoleAvailability providerRoleAvailability = cycleSubspanIdToAvailabilityMap.get(cycleSubspanId);
//                            boolean nextChange = providerRoleAvailability.setAvailabilityCode(AvailabilityCode.values()[providerRoleAvailabilityDto.availabilityCode()]);
//                            change = change || nextChange;
//                        }
//                    }


//                }

//                providerAvailabilityRepository.saveAllAndFlush(toPersist);

//                return providerRoleAvailabilityDtoList;
            } catch (Exception e) {
                System.out.println(e.getMessage());
            throw new RuntimeException(e);

            }
    }

    private static boolean saveAvailabilityPredicate(ProviderRoleAvailabilityDto dto) {
        return true;
    }

    @Transactional
    public List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> patchProviderRoleSuitabilityList(List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> dtoList) {
        Map<Boolean, List<ProviderRoleTypeWorkTaskTypeSuitabilityDto>> isExistingPartitionMap = dtoList.stream().collect(Collectors.partitioningBy(dto -> dto.id() < TRANSIENT_ID_OFFSET));
        Predicate<ProviderRoleTypeWorkTaskTypeSuitabilityDto> saveRatingPredicate = ProviderRoleService::saveRatingPredicate;
        final ProviderRoleType providerRoleType = providerRoleTypeRepository.findById(ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM).orElseThrow();
        BiFunction<WorkTaskType, Party, ProviderRoleTypeWorkTaskTypeSuitability> intersectionMapper = (workTaskType, party) -> new ProviderRoleTypeWorkTaskTypeSuitability(party, providerRoleType, workTaskType);
        return suitabilityEntityHandler.getPatchedIntersectionEntityDtos(isExistingPartitionMap, saveRatingPredicate, intersectionMapper, this::patchProviderRoleTypeSuitability);
    }



    private static boolean saveRatingPredicate(ProviderRoleTypeWorkTaskTypeSuitabilityDto dto) {
        return dto.rating() > 0;
    }

    private void patchProviderRoleTypeSuitability(ProviderRoleTypeWorkTaskTypeSuitabilityDto dto, ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability) {
        providerRoleTypeWorkTaskTypeSuitability.setRating(dto.rating());
    }

    @Transactional(rollbackForClassName = "RuntimeException.class")
    public List<ProviderRoleDto> patchProviderRoles(List<ProviderRoleDto> providerRoleDtos) {


            try {
                Set<Long> idSet = providerRoleDtos.stream().map(ProviderRoleDto::id).collect(Collectors.toSet());
                Map<Long, ProviderRole> providerRoleMap = providerRoleRepository.findAllById(idSet).stream().collect(Collectors.toMap(
                        Role::getId,
                        Function.identity()
                ));

                for (ProviderRoleDto providerRoleDto : providerRoleDtos) {
                    ProviderRole providerRole = providerRoleMap.get(providerRoleDto.id());
                    this.updateProviderRole(providerRole, providerRoleDto);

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

                if (providerRoleDto.partyId() != null && providerRoleDto.partyId() < TRANSIENT_ID_OFFSET) {
                    Long partyId = providerRoleDto.partyId();
                    Optional<Party> byId = partyRepository.findById(partyId);
                    party = byId.orElseThrow();
                } else {
                    party = personService.createNewPerson(providerRoleDto.firstName(), providerRoleDto.lastName());
                }
                final Party definedParty = party;
                ProviderRoleType teacherType = providerRoleTypeRepository.findByName(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME);

                Optional<KnowledgeDomain> byId = knowledgeDomainRepository.findById(providerRoleDto.knowledgeDomain().id());
                KnowledgeDomain knowledgeDomain = byId.orElseThrow();
                ProviderRole providerRole = new ProviderRole(knowledgeDomain, party);

                providerRole.setName(PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME);
                providerRole.setType(teacherType);
                providerRoleRepository.save(providerRole);
                List<WorkTaskType> allWorkTaskTypes = workTaskTypeRepository.findAll();
//                List<ProviderRoleTypeWorkTaskTypeSuitability> providerRoleTypeWorkTaskTypeSuitabilityList = allWorkTaskTypes.stream().map(workTaskType -> new ProviderRoleTypeWorkTaskTypeSuitability(definedParty, teacherType, workTaskType).setRating(0F).setWorkTaskType(workTaskType)).toList();
//                definedParty.getWorkTaskTypeProviderRoleTypeSuitabilities().addAll(providerRoleTypeWorkTaskTypeSuitabilityList);

//                workTaskCompetencyRepository.saveAll(providerRoleTypeWorkTaskTypeSuitabilityList);
                List<ProviderRoleAvailability> providerRoleAvailabilityList = cycleSubspanRepository.findAll().stream().map(cs -> new ProviderRoleAvailability(providerRole, cs, AvailabilityCode.FALSE)).toList();
                providerAvailabilityRepository.saveAllAndFlush(providerRoleAvailabilityList);


                return ProviderRoleDto.extract(providerRole);
            } catch (Exception e) {
                System.out.println(e.getMessage());
                throw new RuntimeException(e);
            }

    }

    public Map<Long, List<ProviderRoleTypeWorkTaskTypeSuitabilityDto>> getProviderRoleTypeWorkTaskTypeSuitabilityByIntersection(List<Long> partyIdList, List<Long> workTaskTypeIds) {

        final ProviderRoleType byId = providerRoleTypeRepository.findById(ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM).orElseThrow();
        final AtomicLong transientIdCounter = new AtomicLong(TRANSIENT_ID_OFFSET);

        Specification<ProviderRoleTypeWorkTaskTypeSuitability> spec = Specification.where(null);
        spec = spec.and(WorkTaskCompetencySpec.hasPartyIdIn(new HashSet<>((partyIdList))))
                .and(WorkTaskCompetencySpec.hasWorkTaskTypeIdIn(new HashSet<>(workTaskTypeIds)))
                .and(WorkTaskCompetencySpec.hasProviderRoleTypeId(ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM)); // TEMPORARY WORKAROUND TO ONLY LOOK FOR TEACHER ROLE TYPES
        List<ProviderRoleTypeWorkTaskTypeSuitability> all = workTaskCompetencyRepository.findAll(spec);

        Map<Party, List<ProviderRoleTypeWorkTaskTypeSuitability>> collect = all.stream()
                .collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getParty))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue()
                                .stream()
                                .sorted(Comparator.comparingInt(workTaskCompetency -> workTaskTypeIds.indexOf(workTaskCompetency.getWorkTaskType().getId())))
                                .toList()
                ));
        BiFunction<WorkTaskType, Party, ProviderRoleTypeWorkTaskTypeSuitability> intersectionMapper = ((workTaskType, party) -> {
            ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability = new ProviderRoleTypeWorkTaskTypeSuitability(party, byId, workTaskType);
            providerRoleTypeWorkTaskTypeSuitability.setRating(0F);
            providerRoleTypeWorkTaskTypeSuitability.setId(transientIdCounter.incrementAndGet());
            return providerRoleTypeWorkTaskTypeSuitability;
        });
        return suitabilityEntityHandler.buildTable(collect, partyIdList, workTaskTypeIds, intersectionMapper);
    }
}
