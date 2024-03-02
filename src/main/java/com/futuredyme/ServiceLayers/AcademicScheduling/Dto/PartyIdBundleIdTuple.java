package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record PartyIdBundleIdTuple(Long partyId, Long bundleId) {
}
