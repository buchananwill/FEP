package com.futuredyme.Data.Generic;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

import java.util.Set;

public interface PersonRegistryReadOnly {
    Set<Person> getAllEntries();

    ServiceProductCategory getCurrentAcademicLevel(UserPartyRole person);
}
