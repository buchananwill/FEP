package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PersonNameJoin;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.StudentDTO;
import org.hibernate.Hibernate;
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

import static com.futuredyme.Sandbox.CoreTypes.InitializeTypes.*;
import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;
import static com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery.addUserRoleEntityGraph;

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
            Set<Integer> collect = HibernateQuery.getPersonNameJoinsByNameValue(session, nameValue.toLowerCase()).stream().map(PersonNameJoin::getPerson).map(Party::getId).collect(Collectors.toSet());
            List<UserPartyRole> studentRoles = HibernateQuery.getUserRolesByPartyIdSet(session, collect).stream().filter(userRole -> userRole.getName().equals(PartyTypes.STUDENT_USER_ROLE_NAME)).toList();
            List<StudentDTO> list = getStudentDTOs(studentRoles, session);
            studentDTOList.addAll(list);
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
        Map<Integer, String> userRoleIdToNameMap = HibernateQuery.getRoleIdToNameMap(session, roleIdPartyIdMap);
        return studentRoles.stream().map(studentRole ->
                StudentDTO.extractFromUserRoleAndName(studentRole, userRoleIdToNameMap.get(studentRole.getId()))).sorted(Comparator.comparing(StudentDTO::name)).toList();
    }


    public static List<UserPartyRole> getYearGroupsByServiceProductTypeSet(Session session, Set<ServiceProductType> serviceProductTypeSet) {

        SelectionQuery<UserPartyRole> userPartyRoles = session.createSelectionQuery("from UserPartyRole upr " +
                        "where upr.userRoleType.serviceProductType in :serviceProductTypeSet ", UserPartyRole.class)
                .setParameter("serviceProductTypeSet", serviceProductTypeSet);


        return addUserRoleEntityGraph(userPartyRoles, session).getResultList();
    }

    public static int convertYearGroupIntToEntryYear(Integer yearGroupRankInt) {
        return LocalDate.now().getYear() - yearGroupRankInt + ENTRY_YEAR_AT_SECONDARY_UK;
    }

    @NotNull
    public static Function<Party, Person> convertPartyToPersonOrNull() {
        return party -> {
            if (party instanceof Person person) return person;
            else return null;
        };
    }
}
