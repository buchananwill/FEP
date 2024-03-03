package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.LongIdStringNameTuple;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record NewProviderRoleDto(LongIdStringNameTuple knowledgeDomain, String firstName, String lastName, Long partyId) {
}
