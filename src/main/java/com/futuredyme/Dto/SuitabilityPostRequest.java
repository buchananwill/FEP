package com.futuredyme.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record SuitabilityPostRequest(
        WorkTaskTypeListMatrix workTaskTypeMatrix,
        @Min(value = 1, message = "Please provide exactly one role type")
        @Max(value = 1, message = "Please provide exactly one role type")
        List<String> roleTypeNames,
        Float rating
) {
    public SuitabilityPostRequest(
            WorkTaskTypeListMatrix workTaskTypeMatrix,
            List<String> roleTypeNames,
            Float rating) {
        this.workTaskTypeMatrix = workTaskTypeMatrix;
        this.roleTypeNames = roleTypeNames;
        this.rating = rating;
    }

    @Override
    public String toString() {
        return "SuitabilityPostRequest[" +
                "workTaskTypeMatrix=" + workTaskTypeMatrix + ", " +
                "roleTypeNames=" + roleTypeNames + ", " +
                "rating=" + rating + ']';
    }


}
