package com.futuredyme.Dto;

import java.util.List;

public record WorkTaskTypeResourceRequirementPutRequest(
        List<ResourceRequirementItemRequest> resourceRequirementItemRequests,
        WorkTaskTypeMatrix workTaskTypeMatrix
) {
}
