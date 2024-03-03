package com.futuredyme.ServiceLayers.Dto.Academic;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record PartyIdBundleIdTuple(Long partyId, Long bundleId) {
}
