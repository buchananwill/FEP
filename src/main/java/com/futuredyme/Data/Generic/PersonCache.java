package com.futuredyme.Data.Generic;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductCategoryType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Sandbox.CoreTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.StudentService;
import org.hibernate.Session;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.*;
import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class PersonCache implements PersonRegistryReadOnly {
    private final Map<Person, UserPartyRole> personUserPartyRoleMap = new HashMap<>();
    private final Map<String, Set<ServicePartyRole>> roleTypeNameInstanceMap = new HashMap<>();
    private final Map<ServiceProductCategory, PartyGroup> academicLevelYearGroupMap = new HashMap<>();
    private Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap = new HashMap<UserPartyRole, ServiceProductCycleOrder>();
    private final PartyGroupType yearGroup;
    private PartyGroupType yearGroupCohort = null;
    private final Map<String, ServiceRoleType> serviceRoleTypeMap = new HashMap<String, com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType>();

    public PersonCache(PartyGroupType yearGroup) {
        this.yearGroup = yearGroup;

    }

    public PersonCache(Session openSession) {
        ServiceProductCategoryType academicLevel = AcademicDataService.getUniquelyNamedEntityByName(openSession, ACADEMIC_YEAR_NAME, ServiceProductCategoryType.class);

        this.yearGroup = AcademicDataService.getUniquelyNamedEntityByName(openSession, YEAR_GROUP_TYPE_NAME, PartyGroupType.class);

        this.yearGroupCohort = AcademicDataService.getUniquelyNamedEntityByName(openSession, YEAR_GROUP_COHORT_TYPE_NAME, PartyGroupType.class);

        List<ServiceProductCategory> yearGroupProductCategory = openSession.createSelectionQuery("from ServiceProductCategory spc " +
                        "where spc.serviceProductCategoryType = :spcType", ServiceProductCategory.class)
                .setParameter("spcType", academicLevel)
                .getResultList();

        List<PartyGroup> fromYearGroup = openSession.createSelectionQuery("from PartyGroup pg " +
                "where pg.partyGroupType.name = :yearGroupCohortName", PartyGroup.class)
                .setParameter("yearGroupCohortName", YEAR_GROUP_COHORT_TYPE_NAME)
                .getResultList();

        Map<Integer, PartyGroup> integerPartyGroupMap = new HashMap<>();
        for (PartyGroup partyGroup : fromYearGroup) {
            PartyGroup putResult = integerPartyGroupMap.put(getYearGroupInt(partyGroup), partyGroup);
            if (putResult != null) {
                throw new IllegalStateException("Duplicate key");
            }
        }

        Map<Integer, ServiceProductCategory> integerServiceProductGroupMap = yearGroupProductCategory.stream().collect(Collectors.toMap(
                CoreTypes::getLevel,
                Function.identity()
        ));


        integerPartyGroupMap.keySet().forEach(yearGroupInt ->
            academicLevelYearGroupMap.put(integerServiceProductGroupMap.get(yearGroupInt), integerPartyGroupMap.get(yearGroupInt)));


        openSession.createSelectionQuery("from ServiceRoleType ", ServiceRoleType.class).getResultList().forEach(role -> serviceRoleTypeMap.put(role.getName(), role));

        openSession.createSelectionQuery("from UserPartyRole upr " +
                "where upr.roleName = :studentRoleName", UserPartyRole.class)
                        .setParameter("studentRoleName", STUDENT_USER_ROLE_NAME)
                                .getResultList()
                                        .forEach(userPartyRole -> {
                                            Person apply = StudentService.convertPartyToPersonOrNull().apply(userPartyRole.getPartyAssignedToRole());
                                            if (apply != null) personUserPartyRoleMap.put(apply, userPartyRole);
                                        });

        openSession.createSelectionQuery("from ServiceProductCycleOrder", ServiceProductCycleOrder.class).getResultList().forEach(er -> personElectiveRankingMap.put(er.getServiceUser(), er));
    }





    public Map<ServiceProductCategory, PartyGroup> getAcademicLevelYearGroupMap() {
        return academicLevelYearGroupMap;
    }

    public Map<UserPartyRole, ServiceProductCycleOrder> getPersonElectiveRankingMap() {
        return personElectiveRankingMap;
    }

    public void setPersonElectiveRankingMap(Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap) {
        this.personElectiveRankingMap = personElectiveRankingMap;
    }

    @Override
    public Set<Person> getAllEntries() {
        return Set.copyOf(personUserPartyRoleMap.keySet());
    }

    @Override
    public ServiceProductCategory getCurrentAcademicLevel(UserPartyRole studentUserRole) {
        return studentUserRole.getPartyRoleType().getServiceProductCategory();
    }


    public boolean contains(Person entry) {
        return false;
    }


    public void addPartyRoleInstance(ServicePartyRole entry, ServiceProductCategory yearGroupProductCategory) {
//        this.personAcademicLevelMap.put(entry, serviceProductGroup);

        PartyGroup yearGroup = academicLevelYearGroupMap.computeIfAbsent(yearGroupProductCategory, k -> new PartyGroup()
                .setPartyGroupType(this.yearGroup)
                .setName(yearGroupProductCategory.getName()));

        // Not all groups have "members". "Membership" doesn't give enough information about the basis of the relationship.
        // Replace this naive nesting approach with Relationship-as-first-class-citizen, so capture data about:
        // - Employment, Pastoral organisation groups, Academic organisation groups, and so on.
        // Think about not just what kinds of groups a school has, but also kinds of relationships are formed with those groups.
        yearGroup.addGroupMember(entry.getPartyAssignedToRole());

    }


    public void removePerson(Person entry) {
        this.personUserPartyRoleMap.remove(entry);
    }

    public Map<String, ServiceRoleType> getUserRoleTypesMap() {
        return serviceRoleTypeMap;
    }

    public ServiceRoleType getUserRoleTypeByName(String name) {

        return serviceRoleTypeMap.get(name);
    }

    public void putRoleTypesByTypeName(ServiceRoleType serviceRoleType) {
        serviceRoleTypeMap.put(serviceRoleType.getName(), serviceRoleType);
    }

    public List<UserPartyRole> serviceUserRolesInYear(int academicLevelInt) {
        Optional<ServiceProductCategory> first = academicLevelYearGroupMap.keySet().stream().filter(serviceProductCategory -> serviceProductCategory.getName().contains(String.valueOf(academicLevelInt))).findFirst();
        if (first.isEmpty()) return new ArrayList<>();
        ServiceProductCategory serviceProductCategory = first.get();
        return personUserPartyRoleMap.values().stream().filter(entry -> entry.getPartyRoleType().getServiceProductCategory().equals(serviceProductCategory)).toList();
    }
}
