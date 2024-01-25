package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.NameIdLongTuple;


public record NewProviderRoleDto(NameIdLongTuple knowledgeDomain, String firstName, String lastName, Long partyId) {
}
