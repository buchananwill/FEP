package com.futuredyme.Data.Generic;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

import java.util.*;

import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

public class PersonCache implements PersonRegistryReadOnly {
    private final Map<Person, UserPartyRole> personUserPartyRoleMap = new HashMap<>();
    private final Set<ServiceCategory> academicLevelYearGroupSet = new HashSet<>();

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

        personUserPartyRoleMap.values().stream().map(userPartyRole -> userPartyRole.getServiceRoleType().getServiceProductType().getServiceCategory()).distinct().forEach(academicLevelYearGroupSet::add);

    }





    public Set<ServiceCategory> getAcademicLevelYearGroupSet() {
        return academicLevelYearGroupSet;
    }


    public List<UserPartyRole> serviceUserRolesInYear(int academicLevelInt) {
        Optional<ServiceCategory> first = academicLevelYearGroupSet.stream().filter(serviceProductCategory -> serviceProductCategory.getName().contains(String.valueOf(academicLevelInt))).findFirst();
        if (first.isEmpty()) return new ArrayList<>();
        ServiceCategory serviceCategory = first.get();
        return personUserPartyRoleMap.values().stream().filter(entry -> entry.getServiceRoleType().getServiceProductType().equals(serviceCategory)).toList();
    }
}
