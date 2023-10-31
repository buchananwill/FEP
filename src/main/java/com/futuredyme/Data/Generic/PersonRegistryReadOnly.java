package com.futuredyme.Data.Generic;


import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

import java.util.Set;

public interface PersonRegistryReadOnly {
    Set<Person> getAllEntries();

    ServiceProductGroup getCurrentAcademicLevel(Person person);
}
