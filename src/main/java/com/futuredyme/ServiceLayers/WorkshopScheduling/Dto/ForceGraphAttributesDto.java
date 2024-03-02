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
        // true range: [0,1]
        @GenerateSelectiveContextListener
        Float centerStrength,
        // true range: [0,1]
        @GenerateSelectiveContextListener
        Float collideStrength,
        @GenerateSelectiveContextListener
        Float linkDistance,

        // true range: [0,2] (values above 1.5 cause mayhem)
        @GenerateSelectiveContextListener
        Float linkStrength,
        // true range: [-100,100]
        @GenerateSelectiveContextListener
        Float manyBodyStrength,
        @GenerateSelectiveContextListener
        Float manyBodyTheta,
        // true range: [1, ]
        @GenerateSelectiveContextListener
        Float manyBodyMinDistance,
        // true range: [0, ]
        @GenerateSelectiveContextListener
        Float manyBodyMaxDistance,
        // true range: [0,1]
        @GenerateSelectiveContextListener
        Float forceXStrength,
        // true range: [0,1]
        @GenerateSelectiveContextListener
        Float forceYStrength,
        // true range: [0,1]
        @GenerateSelectiveContextListener
        Float forceRadialStrength,
        @GenerateSelectiveContextListener
        Float forceRadialXRelative,
        @GenerateSelectiveContextListener
        Float forceRadialYRelative
) implements Serializable {
}