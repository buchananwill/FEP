package com.futuredyme.ServiceLayers.Dto.Generic.Primary;

import com.futuredyme.Data.Generic.Party.Person;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * DTO for {@link Person}
 */
@GenerateZodSchema
public record PersonDto(
        Long id,
        LocalDate dateOfBirth,
        String personalName,

        String familyName
) implements Serializable {

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "party_id = " + id + ", " +
                "dateOfBirth = " + dateOfBirth + ", " +
                "personalNamePersonalName = " + personalName + ", " +
                "familyNameFamilyName = " + familyName + ")";
    }
}