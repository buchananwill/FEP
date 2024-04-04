package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Party.Person.PersonName;
import com.futuredyme.ServiceLayers.Repositories.PersonNameRepository;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PersonService {

    private final PersonNameRepository personNameRepository;
    private final PersonRepository personRepository;

    public PersonService(PersonNameRepository personNameRepository,
                         PersonRepository personRepository) {
        this.personNameRepository = personNameRepository;
        this.personRepository = personRepository;
    }


    @Transactional
    public Person createNewPerson(String firstName, String lastName) {
        PersonName firstNameEntity = getPersonNameEntity(firstName);
        PersonName lastNameEntity = getPersonNameEntity(lastName);
        Person person = new Person(firstNameEntity, lastNameEntity);
        return personRepository.save(person);

    }

    private PersonName getPersonNameEntity(String name) {
        Optional<PersonName> byValue = personNameRepository.findByValue(name);

        return byValue.orElseGet(() -> personNameRepository.save(new PersonName(name)));
    }


}
