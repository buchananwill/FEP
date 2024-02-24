package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.LongIdStringNameTuple;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record NewProviderRoleDto(LongIdStringNameTuple knowledgeDomain, String firstName, String lastName, Long partyId) {
}
