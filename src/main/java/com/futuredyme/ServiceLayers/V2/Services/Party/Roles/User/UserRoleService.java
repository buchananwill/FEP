package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Dto.HierarchyEnrollmentRequest;
import com.futuredyme.Dto.mapping.UserRoleViewMapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.Dto.WorkProjectSeriesEnrollmentDto;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class UserRoleService extends AbstractBaseWithTypeService<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> {

    private final UserRoleRepository userRoleRepository;

    private final UserRoleTypeService userRoleTypeService;

    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    private final PartyRepository partyRepository;
    private final PersonService personService;
    private final ScheduleService scheduleService;
    private final OrganizationService organizationService;
    private final WorkProjectSeriesEnrollmentRepository workProjectSeriesEnrollmentRepository;
    private final UserRoleViewRepository userRoleViewRepository;
    private final UserRoleViewMapper userRoleViewMapper;

    public UserRoleService(UserRoleRepository userRoleRepository, UserRoleTypeRepository userRoleTypeRepository, UserRoleTypeService userRoleTypeService, KnowledgeLevelSeriesService knowledgeLevelSeriesService, PartyRepository partyRepository, PersonService personService, ScheduleService scheduleService, OrganizationService organizationService,
                           WorkProjectSeriesEnrollmentRepository workProjectSeriesEnrollmentRepository,
                           UserRoleViewRepository userRoleViewRepository,
                           UserRoleViewMapper userRoleViewMapper) {
        this.userRoleRepository = userRoleRepository;
        this.userRoleTypeService = userRoleTypeService;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.partyRepository = partyRepository;
        this.personService = personService;
        this.scheduleService = scheduleService;
        this.organizationService = organizationService;
        this.workProjectSeriesEnrollmentRepository = workProjectSeriesEnrollmentRepository;
        this.userRoleViewRepository = userRoleViewRepository;
        this.userRoleViewMapper = userRoleViewMapper;
    }

    @Override
    protected JpaRepository<UserRole, Long> getRepository() {
        return userRoleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<UserRole> getSpecificationExecutor() {
        return userRoleRepository;
    }

    @Override
    protected TypeService<UserRole, UserRoleType, UserRoleTypeDto> getTypeService() {
        return userRoleTypeService;
    }

    @Override
    protected BiFunction<UserRoleType, UserRoleDto, UserRole> getCreateEntityWithTypeAndDtoFunction() {
        return ((userRoleType, userRoleDto) -> {
            List<String> stringList = Arrays.stream(userRoleDto.partyName().split(",")).map(String::trim).toList();
            String firstName = stringList.get(0);
            String lastName = stringList.get(stringList.size() - 1);
            Person person = personService.getOrCreateEntity(new PersonDto(null, userRoleDto.partyDateOfBirth(), firstName, lastName)); // Todo: replace this with a PartyFactory that gets the appropriate party type from the userRoleDto.
            KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevelSeriesService.getEntityById(userRoleDto.knowledgeLevelSeriesId());
            return createUserRole(userRoleType, knowledgeLevelSeries, person);
        });
    }

    @NotNull
    public static UserRole createUserRole(UserRoleType userRoleType, KnowledgeLevelSeries knowledgeLevelSeries, Party party) {
        UserRole userRole = new UserRole(knowledgeLevelSeries, party);
        userRole.setType(userRoleType);
        return userRole;
    }

    @Override
    public List<UserRoleDto> getDtoList() {
        return userRoleViewRepository.findAll()
                .stream()
                .map(userRoleViewMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    protected Function<UserRoleDto, UserRoleTypeDto> getTypeDtoFromDtoExtractor() {
        return UserRoleDto::userRoleType;
    }

    @Override
    protected PatchFromDto<UserRole, UserRoleDto> getPatchWithoutType() {
        return (userRole, userRoleDto) -> {
            userRole.setName(userRoleDto.name());
            return userRole;
        };
    }


    @Transactional
    public List<WorkProjectSeriesEnrollmentDto> enrollUsersInHierarchy(HierarchyEnrollmentRequest request) {
        List<WorkProjectSeriesEnrollmentDto> response = new ArrayList<>();
        Schedule schedule = scheduleService.getEntityById(request.scheduleId());

        for (Map.Entry<Long, List<Long>> entry : request.organizationIdToUserRoleIdList().entrySet()) {
            Long orgId = entry.getKey();
            List<Long> list = entry.getValue();
            Organization entityById = organizationService.getEntityById(orgId);
            List<UserRole> userRoleList = userRoleRepository.findAllById(list);
            List<WorkProjectSeriesEnrollment> enrollmentList = userRoleList.stream().map(user -> user.enrollInNonOverlappingHierarchy(entityById, schedule))
                    .flatMap(Collection::stream)
                    .toList();
            List<WorkProjectSeriesEnrollment> enrollmentListSaved = workProjectSeriesEnrollmentRepository.saveAll(enrollmentList);
            enrollmentListSaved.stream().map(SelfSerializing::convertToDto).forEach(response::add);
        }
        return response;
    }
}
