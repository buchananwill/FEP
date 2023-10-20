package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase;
import org.hibernate.Session;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.JuddCoursePresets.ACADEMIC_LEVEL;
import static com.futuredyme.Sandbox.JuddCoursePresets.YEAR_GROUP;
import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class PersonCache implements PersonRegistryReadOnly{
    private final Map<Person, ServiceProductGroup> personAcademicLevelMap = new HashMap<>();
    private final Map<String, PartyRole> declarativeRoles = new HashMap<>();
    private final Map<ServiceProductGroup, PartyGroup> academicLevelYearGroupMap = new HashMap<>();
    private Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();

    public PersonCache() {
    }

    public PersonCache(Session openSession) {
        List<ServiceProductGroup> serviceProductGroups = openSession.createSelectionQuery("from ServiceProductGroup spg " +
                        "where spg.serviceProductGroupType = :spgType", ServiceProductGroup.class)
                .setParameter("spgType", ACADEMIC_LEVEL)
                .getResultList();

        List<PartyGroup> fromYearGroup = openSession.createSelectionQuery("from PartyGroup " +
                "where PartyGroupType = :partyGroupType", PartyGroup.class)
                .setParameter("partyGroupType", YEAR_GROUP)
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

        openSession.createSelectionQuery("from PartyRole", PartyRole.class).getResultList().forEach(role -> declarativeRoles.put(role.getRoleName(), role));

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


    public void addPerson(Person entry, ServiceProductGroup serviceProductGroup) {
        this.personAcademicLevelMap.put(entry, serviceProductGroup);
        PartyGroup yearGroup = academicLevelYearGroupMap.computeIfAbsent(serviceProductGroup, k -> new PartyGroup());
        yearGroup.setPartyGroupType(YEAR_GROUP);
        yearGroup.addParty(entry);
        yearGroup.setGroupName(new GroupName(serviceProductGroup.getGroupName()));
    }


    public void removePerson(Person entry) {
        this.personAcademicLevelMap.remove(entry);
    }

    public Map<String, PartyRole> getDeclarativeRoles() {
        return declarativeRoles;
    }

    public PartyRole getDeclarativeRoleByName(String name) {
        return declarativeRoles.get(name);
    }

    public void putDeclarativeRoleByName(PartyRole partyRole) {
        declarativeRoles.put(partyRole.getRoleName(), partyRole);
    }

    public List<Person> getPersonsInYear(int academicLevelId) {
        return personAcademicLevelMap.entrySet().stream().filter(entry -> getYearGroupInt(entry.getValue())==academicLevelId).map(Map.Entry::getKey).toList();
    }
}
