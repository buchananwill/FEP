package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.MetaData.Relationships.ForceGraphAttributes;
import org.javatozod.GenerateSelectiveContextListener;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ForceGraphAttributes}
 */
@GenerateZodSchema
public record ForceGraphAttributesDto(
        Long id,
        @GenerateSelectiveContextListener
        Float centerStrength,
        @GenerateSelectiveContextListener
        Float collideStrength,
        @GenerateSelectiveContextListener
        Float linkDistance,

        @GenerateSelectiveContextListener
        Float linkStrength,
        @GenerateSelectiveContextListener
        Float manyBodyStrength,
        @GenerateSelectiveContextListener
        Float manyBodyTheta,
        @GenerateSelectiveContextListener
        Float manyBodyMinDistance,
        @GenerateSelectiveContextListener
        Float manyBodyMaxDistance,
        @GenerateSelectiveContextListener
        Float forceXStrength,
        @GenerateSelectiveContextListener
        Float forceYStrength,
        @GenerateSelectiveContextListener
        Float forceRadialStrength,
        @GenerateSelectiveContextListener
        Float forceRadialXRelative,
        @GenerateSelectiveContextListener
        Float forceRadialYRelative
) implements Serializable {
}