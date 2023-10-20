package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;

import java.util.Set;

public interface PersonRegistryReadOnly {
    Set<Person> getAllEntries();

    ServiceProductGroup getCurrentAcademicLevel(Person person);
}
