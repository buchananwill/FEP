package com.futuredyme.Data.Generic;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

import java.util.*;

import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

public class PersonCache implements PersonRegistryReadOnly {
    private final Map<Person, UserPartyRole> personUserPartyRoleMap = new HashMap<>();
    private final Set<ServiceProductCategory> academicLevelYearGroupSet = new HashSet<>();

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

        personUserPartyRoleMap.values().stream().map(userPartyRole -> userPartyRole.getServiceRoleType().getServiceProductType()).distinct().forEach(academicLevelYearGroupSet::add);

    }





    public Set<ServiceProductCategory> getAcademicLevelYearGroupSet() {
        return academicLevelYearGroupSet;
    }


    public List<UserPartyRole> serviceUserRolesInYear(int academicLevelInt) {
        Optional<ServiceProductCategory> first = academicLevelYearGroupSet.stream().filter(serviceProductCategory -> serviceProductCategory.getName().contains(String.valueOf(academicLevelInt))).findFirst();
        if (first.isEmpty()) return new ArrayList<>();
        ServiceProductType serviceProductCategory = first.get();
        return personUserPartyRoleMap.values().stream().filter(entry -> entry.getServiceRoleType().getServiceProductType().equals(serviceProductCategory)).toList();
    }
}
