package com.futuredyme.Dto.Bespoke;

import com.futuredyme.Dto.Generic.Utility.LongIdStringNameTuple;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record NewProviderRoleDto(LongIdStringNameTuple knowledgeDomain, String firstName, String lastName, Long partyId) {
}
