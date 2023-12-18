package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.StudentDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.SelectionQuery;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;
import static com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery.addUserRoleEntityGraph;
import static com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery.getDisplayNameFromList;

@Service
public class StudentService {

    private final SessionFactory sessionFactory;

    public StudentService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public  List<StudentDTO> getStudents() {
        List<StudentDTO> studentDTOList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<UserPartyRole> studentRoles = HibernateQuery.getStudentRoles(session);
            List<StudentDTO> list = getStudentDTOs(studentRoles, session);
            studentDTOList.addAll(list);
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }
        return studentDTOList;
    }

    public List<StudentDTO> getStudentsByFirstOrLastName(String nameValue) {
        List<StudentDTO> studentDTOList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<PersonNameJoin> personNameJoinsByNameValue = HibernateQuery.getPersonNameJoinsByNameValue(session, nameValue);
            Map<Integer, List<PersonNameJoin>> partyIdToPnjListMap = personNameJoinsByNameValue.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));
            List<PersonNameJoin> firstAndLastNamesByPartyIds = HibernateQuery.findFirstAndLastNamesByPartyIds(session, partyIdToPnjListMap.keySet());
            Map<Integer, List<PersonNameJoin>> firstAndLastNamesByPersonId = firstAndLastNamesByPartyIds.stream().collect(Collectors.groupingBy(personNameJoin -> personNameJoin.getPerson().getId()));
            List<UserPartyRole> userRolesByPartyIdSet = HibernateQuery.getUserRolesByPartyIdSet(session, partyIdToPnjListMap.keySet());
            List<UserPartyRole> studentRoles = userRolesByPartyIdSet.stream().filter(userRole -> userRole.getName().equals(PartyTypes.STUDENT_USER_ROLE_NAME)).toList();
            Map<Integer, List<PersonNameJoin>> userIdToPersonNameJoinListMap = studentRoles.stream().collect(Collectors.toMap(
                    UserPartyRole::getId,
                    studentRole -> firstAndLastNamesByPersonId.get(studentRole.getPartyAssignedToRole().getId())
            ));
            Map<Integer, String> integerStringMap = extractUserIdToStringNameMap(userIdToPersonNameJoinListMap);
            Map<Integer, Integer> userIdToMaxKnowledgeLevelInt = getUserIdToMaxKnowledgeLevelInt(studentRoles, session);
            for (UserPartyRole studentRole : studentRoles) {
                StudentDTO studentDTO = StudentDTO.extractFromUserRoleAndName(studentRole, integerStringMap.get(studentRole.getId()), userIdToMaxKnowledgeLevelInt.get(studentRole.getId()));
                studentDTOList.add(studentDTO);
            }
            studentDTOList.sort(Comparator.comparing(StudentDTO::name));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }
        return studentDTOList;
    }

    @NotNull
    public static List<StudentDTO> getStudentDTOs(List<UserPartyRole> studentRoles, Session session) {
        Map<Integer, Integer> roleIdPartyIdMap = studentRoles.stream().collect(Collectors.toMap(
                UserPartyRole::getId,
                role -> role.getPartyAssignedToRole().getId()
        ));
        Map<Integer, List<PersonNameJoin>> partyIdToNameMap = HibernateQuery.getPartyIdToNameMap(session, roleIdPartyIdMap);

        Map<Integer, List<PersonNameJoin>> userIdToPersonNameListMap = studentRoles.stream().collect(Collectors.toMap(
                UserPartyRole::getId,
                userPartyRole -> partyIdToNameMap.get(userPartyRole.getPartyAssignedToRole().getId())
        ));

        Map<Integer, String> userIdToNameMap = extractUserIdToStringNameMap(userIdToPersonNameListMap);


        Map<Integer, Integer> userIdToMaxKnowledgeLevelInt = getUserIdToMaxKnowledgeLevelInt(studentRoles, session);

        List<StudentDTO> list = new ArrayList<>();
        for (UserPartyRole studentRole : studentRoles) {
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
    private static Map<Integer, Integer> getUserIdToMaxKnowledgeLevelInt(List<UserPartyRole> studentRoles, Session session) {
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


    public static List<UserPartyRole> getUserPartyRolesByKnowledgeLevel(Session session, KnowledgeLevel knowledgeLevel) {

        SelectionQuery<UserPartyRole> userPartyRoles = session.createSelectionQuery("from UserPartyRole upr " +
                        "join ServiceRequirement sr on sr.userPartyRole = upr " +
                        "where sr.knowledgeLevel = :knowledgeLevel", UserPartyRole.class)
                .setParameter("knowledgeLevel", knowledgeLevel);


        return addUserRoleEntityGraph(userPartyRoles, session).getResultList();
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
}
