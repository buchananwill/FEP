package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record KnowledgeDomainWorkProjection(
        KnowledgeDomainDto knowledgeDomainDto,
        Double totalWork,
        Double minimumBandwidth
) {
}
