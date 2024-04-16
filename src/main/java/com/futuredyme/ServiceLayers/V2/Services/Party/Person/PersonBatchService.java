package com.futuredyme.ServiceLayers.V2.Services.Party.Person;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class PersonBatchService extends AbstractBatchService<
        Person,
        PersonDto,
        Long> {

    private final PersonService personService;

    public PersonBatchService(PersonService personService) {
        this.personService = personService;
    }

    @Override
    protected AbstractBaseService<Person, PersonDto, Long> getAbstractBaseService() {
        return personService;
    }
}
