package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.PartyType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link Party}
 */
@GenerateZodSchema
public class PartyDto implements Serializable {
    private final Long id;
    private final String name;
    private final PartyType partyType;

    public PartyDto(Long id, String name, PartyType partyType) {
        this.id = id;
        this.name = name;
        this.partyType = partyType;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PartyDto entity = (PartyDto) o;
        return Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ")";
    }

    public String getName() {
        return name;
    }

    public static PartyDto extract(Party party) {
        return new PartyDto(
                party.getId(),
                party.getName(),
                party.getPartyType()
        );
    }

    public PartyType getPartyType() {
        return partyType;
    }

}