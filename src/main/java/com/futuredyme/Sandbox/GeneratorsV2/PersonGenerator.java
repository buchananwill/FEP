package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeTransformer.makeIdTransient;

@Component
public class PersonGenerator implements Supplier<Person> {

    private final PersonService personService;

    private final AtomicInteger creationCounter = new AtomicInteger(0);

    public PersonGenerator(PersonService personService) {
        this.personService = personService;
    }

    /**
     * Returns negative ID as transient ID.
     * */
    private Person convertToPerson(int i) {
        PersonDto personDto = new PersonDto(makeIdTransient(i), LocalDate.now(), RandomNameGenerator.getRandomFirstName(), RandomNameGenerator.getRandomLastName());
        return personService.getOrCreateEntity(personDto);
    }

    @Override
    public Person get() {
        return convertToPerson(creationCounter.getAndIncrement());

    }
}
