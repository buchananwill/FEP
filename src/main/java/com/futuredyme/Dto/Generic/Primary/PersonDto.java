package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Party.Person.Person;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * DTO for {@link Person}
 */
@GenerateZodSchema
public record PersonDto (
        Long id,
        LocalDate dateOfBirth,
        String personalName,

        String familyName
) implements Serializable, DtoWrapper<Person, PersonDto, Long> {

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "party_id = " + id + ", " +
                "dateOfBirth = " + dateOfBirth + ", " +
                "personalNamePersonalName = " + personalName + ", " +
                "familyNameFamilyName = " + familyName + ")";
    }

    @Override
    public PersonDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}