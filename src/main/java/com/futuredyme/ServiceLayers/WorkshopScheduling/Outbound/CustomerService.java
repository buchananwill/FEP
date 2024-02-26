package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.WorkTaskDto;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Party.PersonNameJoin;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CycleWorkshopGenerators.WorkshopConstants;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import com.futuredyme.ServiceLayers.Database.SessionManager;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.UserRoleDto;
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

import static com.futuredyme.ServiceLayers.Database.Utils.getUserRoleEntityGraph;
import static com.futuredyme.ServiceLayers.Database.Utils.getDisplayNameFromList;

@Service
public class CustomerService {

    private final SessionFactory sessionFactory;

    private final SessionManager<WorkTaskDto> workShopTaskDtoSessionManager;

    public CustomerService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        workShopTaskDtoSessionManager = new SessionManager<>(sessionFactory);
    }

    public  List<UserRoleDto> getCustomers() {
        List<UserRoleDto> customerDtoList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<UserRole> customerRoles = Find.findUserRolesByName(session, WorkshopConstants.CUSTOMER);
            customerRoles.stream().map(UserRoleDto::new).forEach(customerDtoList::add);
        } catch (Exception e) {
            System.out.println(e);
        }
        return customerDtoList;
    }

    public List<UserRoleDto> getCustomersByFirstOrLastName(String nameValue) {
        List<UserRoleDto> customerDtoList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<PersonNameJoin> personNameJoinsByNameValue = Find.findPersonNameJoinsByNameValue(session, nameValue);
            Map<Long, List<PersonNameJoin>> partyIdToPnjListMap = personNameJoinsByNameValue.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));
            List<PersonNameJoin> firstAndLastNamesByPartyIds = Find.findFirstAndLastNamesByPartyIds(session, partyIdToPnjListMap.keySet());
            Map<Long, List<PersonNameJoin>> firstAndLastNamesByPersonId = firstAndLastNamesByPartyIds.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));
            List<UserRole> userRolesByPartyIdSet = Find.findUserRolesByPartyIdSet(session, partyIdToPnjListMap.keySet());
            List<UserRole> customerRoles = userRolesByPartyIdSet.stream().filter(userRole -> userRole.getName().equals(WorkshopConstants.CUSTOMER)).toList();
            Map<Long, List<PersonNameJoin>> userIdToPersonNameJoinListMap = customerRoles.stream().collect(Collectors.toMap(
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

    public UserRoleDto getCustomerById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                List<UserRole> userPartyRolesByIdSet = Find.findUserPartyRolesByIdSet(session, Set.of(id));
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

    public List<WorkTaskDto> getWorkshopTasks(Long userRoleId) {
        Function<Session, List<WorkTaskDto>> retrievalFunction = (session) -> {
            List<WorkTask> workTaskList = session.createSelectionQuery("from WorkTask wt " +
                            "join UserRole ur on wt.creator.id = ur.id " +
                            "where ur.id = :id", WorkTask.class)
                    .setParameter("id", userRoleId)
                    .getResultList();
            return workTaskList.stream().map(WorkTaskDto::extract).toList();
        };

        return workShopTaskDtoSessionManager.getList(retrievalFunction);

    }


    public WorkTaskDto getWorkshopTask(Long id) {
        Function<Session, WorkTaskDto> retrievalFunction = (session) -> {
            WorkTask workTask = Find.findWorkshopTaskById(id, session);
            return WorkTaskDto.extract(workTask);
        };

        return workShopTaskDtoSessionManager.get(retrievalFunction);
    }

    public WorkTaskDto patchWorkshopTask(WorkTaskDto worKTaskDto) {
        Function<Session, WorkTaskDto> patchFunction = (session) -> {
            WorkTask workTaskById = Find.findWorkshopTaskById(worKTaskDto.id(), session);
            LocalDateTime completed = worKTaskDto.completedDate();
            LocalDateTime due = worKTaskDto.dueDate();
            String notes = worKTaskDto.notes();
            workTaskById.setCompletedDate(completed);
            workTaskById.setDueDate(due);
            workTaskById.setNotes(notes);
            return WorkTaskDto.extract(workTaskById);
        };
        return workShopTaskDtoSessionManager.get(patchFunction);
    }
}
