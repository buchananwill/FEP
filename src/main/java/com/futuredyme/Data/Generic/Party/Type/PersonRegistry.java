package com.futuredyme.Data.Generic.Party.Type;

import com.futuredyme.Data.Generic.Party.Role.DeclarativeRole;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearGroup;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class PersonRegistry implements PersonRegistryReadOnly{
    private final Map<Person, AcademicLevel> personAcademicLevelMap = new HashMap<>();
    private final Map<String, DeclarativeRole> declarativeRoles = new HashMap<>();
    private final Map<AcademicLevel, YearGroup> academicLevelYearGroupMap = new HashMap<>();
    private Map<Person, ElectiveRanking> personElectiveRankingMap = new HashMap<>();

    public PersonRegistry() {
    }



    public Map<AcademicLevel, YearGroup> getAcademicLevelYearGroupMap() {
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
    public AcademicLevel getCurrentAcademicLevel(Person person) {
        return personAcademicLevelMap.get(person);
    }


    public boolean contains(Person entry) {
        return false;
    }


    public void addPerson(Person entry, AcademicLevel academicLevel) {
        this.personAcademicLevelMap.put(entry, academicLevel);
        YearGroup yearGroup = academicLevelYearGroupMap.computeIfAbsent(academicLevel, k -> new YearGroup());
        if (yearGroup.getAcademicLevel()==null) yearGroup.setAcademicLevel(academicLevel);
        yearGroup.addParty(entry);
    }


    public void removePerson(Person entry) {
        this.personAcademicLevelMap.remove(entry);
    }

    public Map<String, DeclarativeRole> getDeclarativeRoles() {
        return declarativeRoles;
    }

    public DeclarativeRole getDeclarativeRoleByName(String name) {
        return declarativeRoles.get(name);
    }

    public void putDeclarativeRoleByName(DeclarativeRole declarativeRole) {
        declarativeRoles.put(declarativeRole.getRoleName(), declarativeRole);
    }
}
