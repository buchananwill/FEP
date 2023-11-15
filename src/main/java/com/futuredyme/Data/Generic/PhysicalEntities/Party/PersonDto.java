package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * DTO for {@link Person}
 */
public class PersonDto implements Serializable {
    private final Long party_id;
    private final LocalDate dateOfBirth;
    private final String personalNamePersonalName;
    private final String familyNameFamilyName;

    public PersonDto(Long party_id, LocalDate dateOfBirth, String personalNamePersonalName, String familyNameFamilyName) {
        this.party_id = party_id;
        this.dateOfBirth = dateOfBirth;
        this.personalNamePersonalName = personalNamePersonalName;
        this.familyNameFamilyName = familyNameFamilyName;
    }

    public Long getParty_id() {
        return party_id;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getPersonalNamePersonalName() {
        return personalNamePersonalName;
    }

    public String getFamilyNameFamilyName() {
        return familyNameFamilyName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PersonDto entity = (PersonDto) o;
        return Objects.equals(this.party_id, entity.party_id) &&
                Objects.equals(this.dateOfBirth, entity.dateOfBirth) &&
                Objects.equals(this.personalNamePersonalName, entity.personalNamePersonalName) &&
                Objects.equals(this.familyNameFamilyName, entity.familyNameFamilyName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(party_id, dateOfBirth, personalNamePersonalName, familyNameFamilyName);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "party_id = " + party_id + ", " +
                "dateOfBirth = " + dateOfBirth + ", " +
                "personalNamePersonalName = " + personalNamePersonalName + ", " +
                "familyNameFamilyName = " + familyNameFamilyName + ")";
    }
}