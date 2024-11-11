package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeTransformer.makeIdTransient;

@Component
public class PersonGenerator implements Supplier<Person> {

    private final PersonService personService;

    private final AtomicInteger creationCounter = new AtomicInteger(0);
    private final PersonRepository personRepository;

    public PersonGenerator(PersonService personService, PersonRepository personRepository) {
        this.personService = personService;
        this.personRepository = personRepository;
    }

    /**
     * Returns negative ID as transient ID.
     * */
    private Person convertToPerson(int i) {
        PersonDto personDto = new PersonDto(makeIdTransient(i), LocalDate.now(), RandomNameGenerator.getRandomFirstName(), RandomNameGenerator.getRandomLastName());
        return personService.getOrCreateEntity(personDto);
    }

    /**
     * Too slow for batch initialization!
     * */
    @Deprecated
    @Override
    public Person get() {
        return convertToPerson(creationCounter.getAndIncrement());

    }

    public List<Person> generate(int personCount) {
        List<Person> personList = new ArrayList<>();
        for (int i = 0; i < personCount; i++) {
            Person person = new Person();
            person.setFamilyName(RandomNameGenerator.getRandomLastName());
            person.setPersonalName(RandomNameGenerator.getRandomFirstName());
            person.setDateOfBirth(LocalDate.now());
            personList.add(person);
        }
        return personRepository.saveAllAndFlush(personList);
    }
}
