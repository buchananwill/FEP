package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Party.Person.Person;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
        @NotBlank(message = "Must not be blank")
        @Size(min = 1, message = "Please supply a name.")
        String fName,
        @NotBlank(message = "Must not be blank")
        @Size(min = 1, message = "Please supply a name.")
        String lName
) implements Serializable, DtoWrapper<Person, PersonDto, Long>, HasName {

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "party_id = " + id + ", " +
                "dateOfBirth = " + dateOfBirth + ", " +
                "fName = " + fName + ", " +
                "lName = " + lName + ")";
    }

    @Override
    public PersonDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }

    @JsonIgnore
    @Override
    public String getName() {
        return fName + " " + lName;
    }
}