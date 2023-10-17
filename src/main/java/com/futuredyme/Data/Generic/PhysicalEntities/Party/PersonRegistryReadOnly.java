package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Specific.Education.AcademicLevel;

import java.util.Set;

public interface PersonRegistryReadOnly {
    Set<Person> getAllEntries();

    AcademicLevel getCurrentAcademicLevel(Person person);
}
