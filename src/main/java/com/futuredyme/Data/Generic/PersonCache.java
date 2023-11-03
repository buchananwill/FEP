package com.futuredyme.Data.Generic;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.Services.ServiceProductGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrder;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.REST.AcademicScheduling.Services.StudentService;
import com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase;
import org.hibernate.Session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.*;
import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class PersonCache implements PersonRegistryReadOnly {
    private final Map<Person, ServiceProductGroup> personAcademicLevelMap = new HashMap<>();
    private final Map<String, Set<ServicePartyRole>> roleTypeNameInstanceMap = new HashMap<>();
    private final Map<ServiceProductGroup, PartyGroup> academicLevelYearGroupMap = new HashMap<>();
    private Map<UserPartyRole, ServiceProductCycleOrder> personElectiveRankingMap = new HashMap<UserPartyRole, ServiceProductCycleOrder>();
    private final PartyGroupType yearGroup;
    private PartyGroupType yearGroupCohort = null;
    private final Map<String, ServiceRoleType> serviceRoleTypeMap = new HashMap<String, com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType>();

    public PersonCache(PartyGroupType yearGroup) {
        this.yearGroup = yearGroup;

    }

    public PersonCache(Session openSession) {
        ServiceProductGroupType academicLevel = AcademicDataService.getUniquelyNamedEntityByName(openSession, ACADEMIC_LEVEL_NAME, ServiceProductGroupType.class);

        this.yearGroup = AcademicDataService.getUniquelyNamedEntityByName(openSession, YEAR_GROUP_TYPE_NAME, PartyGroupType.class);

        this.yearGroupCohort = AcademicDataService.getUniquelyNamedEntityByName(openSession, YEAR_GROUP_COHORT_TYPE_NAME, PartyGroupType.class);

        List<ServiceProductGroup> serviceProductGroups = openSession.createSelectionQuery("from ServiceProductGroup spg " +
                        "where spg.serviceProductGroupType = :spgType", ServiceProductGroup.class)
                .setParameter("spgType", academicLevel)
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

        Map<Integer, ServiceProductGroup> integerServiceProductGroupMap = serviceProductGroups.stream().collect(Collectors.toMap(
                JuddCoursePresetsFromDatabase::getYearGroupInt,
                Function.identity()
        ));


        integerPartyGroupMap.keySet().forEach(yearGroupInt ->
            academicLevelYearGroupMap.put(integerServiceProductGroupMap.get(yearGroupInt), integerPartyGroupMap.get(yearGroupInt)));
        academicLevelYearGroupMap.forEach((key, value) -> value.getMembersOfGroup().stream()
                .map(StudentService.convertPartyToPersonOrNull())
                .forEach(person -> personAcademicLevelMap.put(person, key)));

        openSession.createSelectionQuery("from ServiceRoleType ", ServiceRoleType.class).getResultList().forEach(role -> serviceRoleTypeMap.put(role.getName(), role));

        openSession.createSelectionQuery("from ServiceProductCycleOrder", ServiceProductCycleOrder.class).getResultList().forEach(er -> personElectiveRankingMap.put(er.getServiceUser(), er));
    }





    public Map<ServiceProductGroup, PartyGroup> getAcademicLevelYearGroupMap() {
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
        return Set.copyOf(personAcademicLevelMap.keySet());
    }

    @Override
    public ServiceProductGroup getCurrentAcademicLevel(Person person) {
        return personAcademicLevelMap.get(person);
    }


    public boolean contains(Person entry) {
        return false;
    }


    public void addPartyRoleInstance(ServicePartyRole entry, ServiceProductGroup serviceProductGroup) {
//        this.personAcademicLevelMap.put(entry, serviceProductGroup);

        PartyGroup yearGroup = academicLevelYearGroupMap.computeIfAbsent(serviceProductGroup, k -> new PartyGroup()
                .setPartyGroupType(this.yearGroup)
                .setName(serviceProductGroup.getGroupName()));

        // Not all groups have "members". "Membership" doesn't give enough information about the basis of the relationship.
        // Replace this naive nesting approach with Relationship-as-first-class-citizen, so capture data about:
        // - Employment, Pastoral organisation groups, Academic organisation groups, and so on.
        // Think about not just what kinds of groups a school has, but also kinds of relationships are formed with those groups.
        yearGroup.addGroupMember(entry.getPartyAssignedToRole());

    }


    public void removePerson(Person entry) {
        this.personAcademicLevelMap.remove(entry);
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

    public List<Person> getPersonsInYear(int academicLevelId) {
        return personAcademicLevelMap.entrySet().stream().filter(entry -> getYearGroupInt(entry.getValue())==academicLevelId).map(Map.Entry::getKey).toList();
    }
}
