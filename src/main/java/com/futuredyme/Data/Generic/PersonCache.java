package com.futuredyme.Data.Generic;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductCategoryType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.StudentService;
import org.hibernate.Session;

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

        personUserPartyRoleMap.values().stream().map(userPartyRole -> userPartyRole.getPartyRoleType().getServiceProductCategory()).distinct().forEach(academicLevelYearGroupSet::add);

    }





    public Set<ServiceProductCategory> getAcademicLevelYearGroupSet() {
        return academicLevelYearGroupSet;
    }


    public List<UserPartyRole> serviceUserRolesInYear(int academicLevelInt) {
        Optional<ServiceProductCategory> first = academicLevelYearGroupSet.stream().filter(serviceProductCategory -> serviceProductCategory.getName().contains(String.valueOf(academicLevelInt))).findFirst();
        if (first.isEmpty()) return new ArrayList<>();
        ServiceProductCategory serviceProductCategory = first.get();
        return personUserPartyRoleMap.values().stream().filter(entry -> entry.getPartyRoleType().getServiceProductCategory().equals(serviceProductCategory)).toList();
    }
}
