package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Dto.Bespoke.StudentDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.SelectionQuery;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

import static com.futuredyme.ServiceLayers.Database.Utils.getDisplayNameFromList;
import static com.futuredyme.ServiceLayers.Database.Utils.getUserRoleEntityGraph;

@Service
public class StudentService {

    private final SessionFactory sessionFactory;

    public StudentService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public  List<StudentDTO> getStudents() {
        List<StudentDTO> studentDTOList = new ArrayList<>();

        return studentDTOList;
    }

    public List<StudentDTO> getStudentsByFirstOrLastName(String nameValue) {
        List<StudentDTO> studentDTOList = new ArrayList<>();

        return studentDTOList;
    }

    @NotNull
    public static List<StudentDTO> getStudentDTOs(List<UserRole> studentRoles, Session session, int yearGroup) {
        return studentRoles.stream().map(role ->
            new StudentDTO(role.getId(), role.getParty().getName(), yearGroup)
        ).toList();

    }


    private static Map<Long, String> extractUserIdToStringNameMap(Map<Long, List<PersonNameJoin>> userRoleIdToNameJoinListMap) {
        Map<Long, String> longToStringMap = new HashMap<>();
        userRoleIdToNameJoinListMap.forEach((key, value) -> longToStringMap.put(key, getDisplayNameFromList(userRoleIdToNameJoinListMap.get(key))));
        return longToStringMap;
    }


    public static List<UserRole> getUserRolesByYearGroupCohort(Session session, Integer yearGroupCohortInt) {
        PartyNode organizationNode = session.createSelectionQuery("from PartyNode pn join " +
                        "Organization o on pn.party = o " +
                        "where o.name = :yearGroupCohort", PartyNode.class)
                .setParameter("yearGroupCohort", String.format("Entry Year %s", yearGroupCohortInt))
                .uniqueResult();

        SelectionQuery<UserRole> userPartyRoles = session.createSelectionQuery("from UserRole ur " +
                        "join Person p on ur.party = p " +
                        "join PartyNode pn on pn.party = p " +
                        "join PartyNodeRelationship pr on pr.child = pn " +
                        "where pr.parent = :parentNode", UserRole.class)
                .setParameter("parentNode", organizationNode);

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
}
