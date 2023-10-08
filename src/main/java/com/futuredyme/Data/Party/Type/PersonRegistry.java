package com.futuredyme.Data.Party.Type;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.ServiceUsers.YearGroup;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class PersonRegistry implements PersonRegistryReadOnly{
    private final Map<Person, AcademicLevel> personAcademicLevelMap = new HashMap<>();

    public Map<AcademicLevel, YearGroup> getAcademicLevelYearGroupMap() {
        return academicLevelYearGroupMap;
    }

    private final Map<AcademicLevel, YearGroup> academicLevelYearGroupMap = new HashMap<>();



    public PersonRegistry() {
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
}
