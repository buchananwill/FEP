package com.futuredyme.DomainData.EducationScheduling;

import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

import java.util.*;

public class PersonCache {
    private final Map<Person, UserPartyRole> personUserPartyRoleMap = new HashMap<>();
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

    public PersonCache(List<UserPartyRole> userPartyRoleList) {

                                        userPartyRoleList.forEach(userPartyRole -> {
                                            Person apply = StudentService.convertPartyToPersonOrNull().apply(userPartyRole.getPartyAssignedToRole());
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


    public List<UserPartyRole> serviceUserRolesInYear(int knowledgeLevelOrdinal) {
        KnowledgeLevel knowledgeLevel = knowledgeLevelMap.get(knowledgeLevelOrdinal);
        if (knowledgeLevel == null ) return new ArrayList<>();
        return personUserPartyRoleMap.values().stream().filter(entry -> entry.getServiceRequirements().stream().anyMatch(serReq -> serReq.getKnowledgeLevel().equals(knowledgeLevel))).toList();
    }
}
