package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.*;
import com.futuredyme.ServiceLayers.Services.Utils.IntersectionEntityHandler;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanRepository;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Dto.Generic.Primary.NewProviderRoleDto;
import com.futuredyme.Dto.Generic.Secondary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Secondary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Dto.Generic.Secondary.ProviderRoleAvailabilityDto;
import com.futuredyme.ServiceLayers.Specifications.WorkTaskCompetencySpec;
import com.futuredyme.ServiceLayers.V2.Services.AbstractIntersectionService;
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

    @Transactional
    public List<ProviderRoleDto> getAllTeachers() {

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
                        (providerAvailability, dto) -> providerAvailability.setAvailabilityCode(AvailabilityCode.values()[dto.availabilityCode()])
                );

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

    private void patchProviderRoleTypeSuitability(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability, ProviderRoleTypeWorkTaskTypeSuitabilityDto dto) {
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
        final AtomicLong transientIdCounter = AbstractIntersectionService.getTransientIdCounter();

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
