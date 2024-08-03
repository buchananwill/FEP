package com.futuredyme.ServiceLayers.V2.Services.Party.Person;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Party.Person.PersonName;
import com.futuredyme.Entities.Party.Person.PersonNameJoin;
import com.futuredyme.ServiceLayers.Repositories.PersonNameJoinRepository;
import com.futuredyme.ServiceLayers.Repositories.PersonNameRepository;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

@Service
public class PersonService extends AbstractBaseService<Person,
        PersonDto,
        Long> {

    private final PersonRepository personRepository;

    private final PersonNameRepository personNameRepository;

    private final PersonNameJoinRepository personNameJoinRepository;

    public PersonService(PersonRepository personRepository, PersonNameRepository personNameRepository, PersonNameJoinRepository personNameJoinRepository) {
        this.personRepository = personRepository;
        this.personNameRepository = personNameRepository;
        this.personNameJoinRepository = personNameJoinRepository;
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
        String personalNameFromDto = personDto.personalName();
        String familyNameFromDto = personDto.familyName();
        boolean personalNameNeedsUpdate = !personalNameFromDto.equals(person.getPersonalName());
        boolean familyNameNeedsUpdate = !familyNameFromDto.equals(person.getFamilyName());
        PersonName updatedPersonal = null;
        PersonName updatedFamily = null;
        if (personalNameNeedsUpdate) {
            updatedPersonal = findOrCreateAndSaveName(personalNameFromDto);
        }
        if (familyNameNeedsUpdate) {
            updatedFamily = findOrCreateAndSaveName(familyNameFromDto);
        }

        List<PersonNameJoin> personNameJoins = person.getPersonNameJoins();
        if (personNameJoins.isEmpty()) {
            personNameJoins.add(new PersonNameJoin(updatedFamily, person, 0));
        } else {
            personNameJoins.get(0).setPersonName(updatedFamily);
        }
        if (personNameJoins.size() >= 2) {
            personNameJoins.get(1).setPersonName(updatedPersonal);
        } else {
            personNameJoins.add(new PersonNameJoin(updatedPersonal, person, 1));
        }
    }

    @NotNull
    private PersonName findOrCreateAndSaveName(String personalNameFromDto) {
        return personNameRepository.findByValue(personalNameFromDto)
                .orElseGet(() -> personNameRepository.save(new PersonName(personalNameFromDto)));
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
