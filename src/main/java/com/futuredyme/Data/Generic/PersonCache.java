package com.futuredyme.Data.Generic;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroupType;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.PartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserRoleType;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Sandbox.CoreTypes;
import com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase;
import org.hibernate.Session;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class PersonCache implements PersonRegistryReadOnly {
    private final Map<Person, ServiceProductGroup> personAcademicLevelMap = new HashMap<>();
    private final Map<String, Set<PartyRole>> roleTypeNameInstanceMap = new HashMap<>();
    private final Map<ServiceProductGroup, PartyGroup> academicLevelYearGroupMap = new HashMap<>();
    private Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();
    private final PartyGroupType yearGroup;
    private final Map<String, ServiceRoleType> serviceRoleTypeMap = new HashMap<String, com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType>();

    public PersonCache(PartyGroupType yearGroup) {
        this.yearGroup = yearGroup;
    }

    public PersonCache(Session openSession) {
        ServiceProductGroupType academicLevel = openSession.createSelectionQuery("from ServiceProductGroupType spgt " +
                        "where spgt.name = :spgtName", ServiceProductGroupType.class)
                .setParameter("spgtName", CoreTypes.ACADEMIC_LEVEL_NAME)
                .uniqueResult();
        this.yearGroup = openSession.createSelectionQuery("from PartyGroupType pgt " +
                        "where pgt.name = :partyGroupTypeName", PartyGroupType.class)
                .setParameter("partyGroupTypeName", CoreTypes.YEAR_GROUP_TYPE_NAME)
                .uniqueResult();

        List<ServiceProductGroup> serviceProductGroups = openSession.createSelectionQuery("from ServiceProductGroup spg " +
                        "where spg.serviceProductGroupType = :spgType", ServiceProductGroup.class)
                .setParameter("spgType", academicLevel)
                .getResultList();

        List<PartyGroup> fromYearGroup = openSession.createSelectionQuery("from PartyGroup pg " +
                "where pg.partyGroupType = :partyGroupType", PartyGroup.class)
                .setParameter("partyGroupType", this.yearGroup)
                .getResultList();

        Map<Integer, PartyGroup> integerPartyGroupMap = fromYearGroup.stream().collect(Collectors.toMap(
                JuddCoursePresetsFromDatabase::getYearGroupInt,
                Function.identity()
        ));

        Map<Integer, ServiceProductGroup> integerServiceProductGroupMap = serviceProductGroups.stream().collect(Collectors.toMap(
                JuddCoursePresetsFromDatabase::getYearGroupInt,
                Function.identity()
        ));


        integerPartyGroupMap.keySet().forEach(yearGroupInt ->
            academicLevelYearGroupMap.put(integerServiceProductGroupMap.get(yearGroupInt), integerPartyGroupMap.get(yearGroupInt)));
        academicLevelYearGroupMap.forEach((key, value) -> value.getMembersOfGroup().stream().filter(party -> party instanceof Person)
                .map(party -> (Person) party)
                .forEach(person -> personAcademicLevelMap.put(person, key)));

        openSession.createSelectionQuery("from UserRoleType", UserRoleType.class).getResultList().forEach(role -> serviceRoleTypeMap.put(role.getName(), role));

        openSession.createSelectionQuery("from ElectiveRanking", ElectiveRanking.class).getResultList().forEach(er -> personElectiveRankingMap.put(er.getConsumer(), er));
    }





    public Map<ServiceProductGroup, PartyGroup> getAcademicLevelYearGroupMap() {
        return academicLevelYearGroupMap;
    }

    public Map<Person, ElectiveRanking> getPersonElectiveRankingMap() {
        return personElectiveRankingMap;
    }

    public void setPersonElectiveRankingMap(Map<Person, ElectiveRanking> personElectiveRankingMap) {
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


    public void addPartyRoleInstance(PartyRole entry, ServiceProductGroup serviceProductGroup) {
//        this.personAcademicLevelMap.put(entry, serviceProductGroup);

        PartyGroup yearGroup = academicLevelYearGroupMap.computeIfAbsent(serviceProductGroup, k -> new PartyGroup()
                .setPartyGroupType(this.yearGroup)
                .setName(serviceProductGroup.getGroupName()));

        // Not all groups have "members". "Membership" doesn't give enough information about the basis of the relationship.
        // Replace this naive nesting approach with Relationship-as-first-class-citizen, so capture data about:
        // - Employment, Pastoral organisation groups, Academic organisation groups, and so on.
        // Think about not just what kinds of groups a school has, but also kinds of relationships are formed with those groups.
        yearGroup.addParty(entry.getPartyAssignedToRole());

    }


    public void removePerson(Person entry) {
        this.personAcademicLevelMap.remove(entry);
    }

    public Map<String, ServiceRoleType> getUserRoleTypesMap() {
        return serviceRoleTypeMap;
    }

    public ServiceRoleType getUserRoleTypeByName(String name) {
        ServiceRoleType userRoleType = serviceRoleTypeMap.get(name);
        if (userRoleType ==null) {
            userRoleType = new ServiceRoleType(name);
            this.putRoleTypesByTypeName(userRoleType);
        }

        return userRoleType;
    }

    public void putRoleTypesByTypeName(ServiceRoleType serviceRoleType) {
        serviceRoleTypeMap.put(serviceRoleType.getName(), serviceRoleType);
    }

    public List<Person> getPersonsInYear(int academicLevelId) {
        return personAcademicLevelMap.entrySet().stream().filter(entry -> getYearGroupInt(entry.getValue())==academicLevelId).map(Map.Entry::getKey).toList();
    }
}
