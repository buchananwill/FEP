package com.futuredyme.Data.Domain.EducationScheduling.Cache;

import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.Party.ServiceRequirement;
import com.futuredyme.Data.Generic.Roles.Party.UserRole;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Services.Academic.StudentService;

import java.util.*;

public class PersonCache {
    private final Map<Person, UserRole> personUserPartyRoleMap = new HashMap<>();
    private final Set<KnowledgeLevel> knowledgeLevelSet = new HashSet<>();

    private final Map<Integer, KnowledgeLevel> knowledgeLevelMap = new HashMap<>();

    /*
    *         openSession.createSelectionQuery("from UserPartyRole upr " +
                "where upr.roleName = :studentRoleName", UserPartyRole.class)
                        .setParameter("studentRoleName", PartyTypes.STUDENT_USER_ROLE_NAME)
                                .getResultList()
    *
    *
    * */

    public PersonCache(List<UserRole> userRoleList) {

                                        userRoleList.forEach(userPartyRole -> {
                                            Person apply = StudentService.convertPartyToPersonOrNull().apply(userPartyRole.getParty());
                                            if (apply != null) personUserPartyRoleMap.put(apply, userPartyRole);
                                        });

        personUserPartyRoleMap.values().forEach(userPartyRole ->
                userPartyRole.getServiceRequirements().stream()
                        .map(ServiceRequirement::getKnowledgeLevel)
                        .distinct()
                        .forEach(knowledgeLevelSet::add));

    }





    public Set<KnowledgeLevel> getKnowledgeLevelSet() {
        return knowledgeLevelSet;
    }


    public List<UserRole> serviceUserRolesInYear(int knowledgeLevelOrdinal) {
        KnowledgeLevel knowledgeLevel = knowledgeLevelMap.get(knowledgeLevelOrdinal);
        if (knowledgeLevel == null ) return new ArrayList<>();
        return personUserPartyRoleMap.values().stream().filter(entry -> entry.getServiceRequirements().stream().anyMatch(serReq -> serReq.getKnowledgeLevel().equals(knowledgeLevel))).toList();
    }
}
