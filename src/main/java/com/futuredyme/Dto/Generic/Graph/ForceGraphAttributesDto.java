package com.futuredyme.Dto.Generic.Graph;

import com.futuredyme.Entities.Closures.ForceGraphAttributes;
import org.javatozod.GenerateSelectiveContextListener;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link ForceGraphAttributes}
 */
public record ForceGraphAttributesDto(
        Long id,
        // true range: [0,1]
        Float centerStrength,
        // true range: [0,1]
        Float collideStrength,
        Float linkDistance,
        // true range: [0,2] (values above 1.5 cause mayhem)
        Float linkStrength,
        // true range: [-100,100]
        Float manyBodyStrength,
        Float manyBodyTheta,
        // true range: [1, ]
        Float manyBodyMinDistance,
        // true range: [0, ]
        Float manyBodyMaxDistance,
        // true range: [0,1]
        Float forceXStrength,
        // true range: [0,1]
        Float forceYStrength,
        // true range: [0,1]
        Float forceRadialStrength,
        Float forceRadialXRelative,
        Float forceRadialYRelative
) implements Serializable {
}