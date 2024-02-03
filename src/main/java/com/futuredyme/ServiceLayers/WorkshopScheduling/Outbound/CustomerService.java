package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTaskDto;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.StudentDTO;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.Inbound.SessionManager;
import com.futuredyme.ServiceLayers.Inbound.Utils;
import com.futuredyme.ServiceLayers.UserRoleDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.SelectionQuery;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Inbound.Utils.getUserRoleEntityGraph;
import static com.futuredyme.ServiceLayers.Inbound.Utils.getDisplayNameFromList;

@Service
public class CustomerService {

    private final SessionFactory sessionFactory;

    private final SessionManager<WorkshopTaskDto> workShopTaskDtoSessionManager;

    public CustomerService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        workShopTaskDtoSessionManager = new SessionManager<>(sessionFactory);
    }

    public  List<UserRoleDto> getCustomers() {
        List<UserRoleDto> customerDtoList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<UserRole> customerRoles = HibernateQuery.findUserRolesByName(session, WorkshopConstants.CUSTOMER);
            customerRoles.stream().map(UserRoleDto::new).forEach(customerDtoList::add);
        } catch (Exception e) {
            System.out.println(e);
        }
        return customerDtoList;
    }

    public List<UserRoleDto> getStudentsByFirstOrLastName(String nameValue) {
        List<UserRoleDto> customerDtoList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<PersonNameJoin> personNameJoinsByNameValue = HibernateQuery.findPersonNameJoinsByNameValue(session, nameValue);
            Map<Integer, List<PersonNameJoin>> partyIdToPnjListMap = personNameJoinsByNameValue.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));
            List<PersonNameJoin> firstAndLastNamesByPartyIds = HibernateQuery.findFirstAndLastNamesByPartyIds(session, partyIdToPnjListMap.keySet());
            Map<Integer, List<PersonNameJoin>> firstAndLastNamesByPersonId = firstAndLastNamesByPartyIds.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));
            List<UserRole> userRolesByPartyIdSet = HibernateQuery.findUserRolesByPartyIdSet(session, partyIdToPnjListMap.keySet());
            List<UserRole> customerRoles = userRolesByPartyIdSet.stream().filter(userRole -> userRole.getName().equals(WorkshopConstants.CUSTOMER)).toList();
            Map<Integer, List<PersonNameJoin>> userIdToPersonNameJoinListMap = customerRoles.stream().collect(Collectors.toMap(
                    UserRole::getId,
                    customerRole -> firstAndLastNamesByPersonId.get(customerRole.getParty().getId())
            ));
            for (UserRole customerRole : customerRoles) {
                UserRoleDto userRoleDto = new UserRoleDto(customerRole);
                customerDtoList.add(userRoleDto);
            }
            customerDtoList.sort(Comparator.comparing(UserRoleDto::partyName));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }
        return customerDtoList;
    }

    @NotNull
    public static List<StudentDTO> getStudentDTOs(List<UserRole> studentRoles, Session session) {
        Map<Integer, Integer> roleIdPartyIdMap = studentRoles.stream().collect(Collectors.toMap(
                UserRole::getId,
                role -> role.getParty().getId()
        ));
        Map<Integer, List<PersonNameJoin>> partyIdToNameMap = Utils.getPartyIdToNameMap(session, roleIdPartyIdMap);

        Map<Integer, List<PersonNameJoin>> userIdToPersonNameListMap = studentRoles.stream().collect(Collectors.toMap(
                UserRole::getId,
                userPartyRole -> partyIdToNameMap.get(userPartyRole.getParty().getId())
        ));

        Map<Integer, String> userIdToNameMap = extractUserIdToStringNameMap(userIdToPersonNameListMap);


        Map<Integer, Integer> userIdToMaxKnowledgeLevelInt = getUserIdToMaxKnowledgeLevelInt(studentRoles, session);

        List<StudentDTO> list = new ArrayList<>();
        for (UserRole studentRole : studentRoles) {
            Integer id = studentRole.getId();
            String string = userIdToNameMap.get(id);
            Integer yearGroup = userIdToMaxKnowledgeLevelInt.get(id);
            StudentDTO studentDTO = StudentDTO.extractFromUserRoleAndName(studentRole, string, yearGroup);
            list.add(studentDTO);
        }
        list.sort(Comparator.comparing(StudentDTO::name));
        return list;
    }

    @NotNull
    private static Map<Integer, Integer> getUserIdToMaxKnowledgeLevelInt(List<UserRole> studentRoles, Session session) {
        Set<ServiceRequirement> serviceRequirements = HibernateQuery.findServiceRequirements(session, studentRoles);

        Map<Integer, List<ServiceRequirement>> collect = serviceRequirements.stream().collect(Collectors.groupingBy(serviceRequirement -> serviceRequirement.getUserPartyRole().getId()));

        Map<Integer, Integer> userIdToMaxKnowledgeLevelInt = new HashMap<>();

        for (Map.Entry<Integer, List<ServiceRequirement>> integerListEntry : collect.entrySet()) {
            int maxLevelInt = integerListEntry.getValue().stream().map(ServiceRequirement::getKnowledgeLevel).mapToInt(KnowledgeLevel::getLevelOrdinal).max().orElse(0);
            userIdToMaxKnowledgeLevelInt.put(integerListEntry.getKey(), maxLevelInt);
        }
        return userIdToMaxKnowledgeLevelInt;
    }

    private static Map<Integer, String> extractUserIdToStringNameMap(Map<Integer, List<PersonNameJoin>> userRoleIdToNameJoinListMap) {
        Map<Integer, String> integerStringMap = new HashMap<>();
        userRoleIdToNameJoinListMap.forEach((key, value) -> integerStringMap.put(key, getDisplayNameFromList(userRoleIdToNameJoinListMap.get(key))));
        return integerStringMap;
    }


    public static List<UserRole> getUserPartyRolesByKnowledgeLevel(Session session, KnowledgeLevel knowledgeLevel) {

        SelectionQuery<UserRole> userPartyRoles = session.createSelectionQuery("from UserRole upr " +
                        "join ServiceRequirement sr on sr.userRole = upr " +
                        "where sr.knowledgeLevel = :knowledgeLevel", UserRole.class)
                .setParameter("knowledgeLevel", knowledgeLevel);


        return getUserRoleEntityGraph(userPartyRoles, session).getResultList();
    }

    public static int convertYearGroupIntToEntryYear(Integer yearGroupRankInt) {
        return LocalDate.now().getYear() - yearGroupRankInt + AcademicConstants.ENTRY_YEAR_AT_SECONDARY_UK;
    }

    @NotNull
    public static Function<Party, Person> convertPartyToPersonOrNull() {
        return party -> {
            if (party instanceof Person person) return person;
            else return null;
        };
    }

    public UserRoleDto getCustomerById(Integer id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                List<UserRole> userPartyRolesByIdSet = HibernateQuery.findUserPartyRolesByIdSet(session, Set.of(id));
                UserRole userRole = userPartyRolesByIdSet.get(0);
                return new UserRoleDto(userRole);
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new RuntimeException(e);
            }
        }
    }

    public List<WorkshopTaskDto> getWorkshopTasks(Integer userRoleId) {
        Function<Session, List<WorkshopTaskDto>> retrievalFunction = (session) -> {
            List<WorkshopTask> workshopTaskList = session.createSelectionQuery("from WorkshopTask wt " +
                            "join UserRole ur on wt.commissioningUser.id = ur.id " +
                            "where ur.id = :id", WorkshopTask.class)
                    .setParameter("id", userRoleId)
                    .getResultList();
            return workshopTaskList.stream().map(WorkshopTaskDto::extract).toList();
        };

        return workShopTaskDtoSessionManager.getList(retrievalFunction);

    }


    public WorkshopTaskDto getWorkshopTask(Long id) {
        Function<Session, WorkshopTaskDto> retrievalFunction = (session) -> {
            WorkshopTask workshopTask = HibernateQuery.findWorkshopTaskById(id, session);
            return WorkshopTaskDto.extract(workshopTask);
        };

        return workShopTaskDtoSessionManager.get(retrievalFunction);
    }

    public WorkshopTaskDto patchWorkshopTask(WorkshopTaskDto workshopTaskDto) {
        Function<Session, WorkshopTaskDto> patchFunction = (session) -> {
            WorkshopTask workshopTaskById = HibernateQuery.findWorkshopTaskById(workshopTaskDto.id(), session);
            LocalDateTime completed = workshopTaskDto.completedDate();
            LocalDateTime due = workshopTaskDto.dueDate();
            String notes = workshopTaskDto.notes();
            workshopTaskById.setCompletedDate(completed);
            workshopTaskById.setDueDate(due);
            workshopTaskById.setNotes(notes);
            return WorkshopTaskDto.extract(workshopTaskById);
        };
        return workShopTaskDtoSessionManager.get(patchFunction);
    }
}
