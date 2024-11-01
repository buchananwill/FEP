package com.futuredyme.ServiceLayers.V2.Services.Party.Person;

import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.function.Function;

@Service
public class PersonService extends AbstractBaseService<Person,
        PersonDto,
        Long> {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    protected Function<PersonDto, Person> getEntityCreateAndSaveFunction() {
        return (personDto -> personRepository.save(getEntityCreationFunction().apply(personDto)));
    }

    @Override
    protected Function<PersonDto, Person> getEntityCreationFunction() {
        return (personDto -> {
            Person person = new Person();
            return getPatchingFunction().apply(person, personDto);
        });
    }

    @Override
    protected PatchFromDto<Person, PersonDto> getPatchingFunction() {
        return ((person, personDto) -> {
            updatePersonalAndFamilyNames(person, personDto);
            updateDateOfBirth(person, personDto);
            return person;
        });
    }

    private void updateDateOfBirth(Person person, PersonDto personDto) {
        LocalDate localDate = personDto.dateOfBirth();
        if (localDate != null) {
            LocalDate dateOfBirth = person.getDateOfBirth();
            if (dateOfBirth != null && !dateOfBirth.equals(localDate)) {
                person.setDateOfBirth(localDate);
            }
        }
    }

    private void updatePersonalAndFamilyNames(Person person, PersonDto personDto) {
        String personalNameFromDto = personDto.fName();
        String familyNameFromDto = personDto.lName();
        boolean personalNameNeedsUpdate = !personalNameFromDto.equals(person.getPersonalName());
        boolean familyNameNeedsUpdate = !familyNameFromDto.equals(person.getFamilyName());

        if (personalNameNeedsUpdate) {
            person.setPersonalName(personalNameFromDto);
        }
        if (familyNameNeedsUpdate) {
            person.setFamilyName(familyNameFromDto);
        }

    }

    @Override
    protected JpaRepository<Person, Long> getRepository() {
        return personRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Person> getSpecificationExecutor() {
        return personRepository;
    }
}
