package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Party.Person;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * DTO for {@link Person}
 */
@GenerateZodSchema
public record PersonDto(
        Integer id,
        LocalDate dateOfBirth,
        String personalNamePersonalName,

        String familyNameFamilyName
) implements Serializable {

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "party_id = " + id + ", " +
                "dateOfBirth = " + dateOfBirth + ", " +
                "personalNamePersonalName = " + personalNamePersonalName + ", " +
                "familyNameFamilyName = " + familyNameFamilyName + ")";
    }
}