package com.futuredyme.Dto;

import java.util.List;

public record WorkTaskTypeResourceRequirementPostRequest(
        List<ResourceRequirementItemRequest> resourceRequirementItemRequests,
        WorkTaskTypeListMatrix workTaskTypeMatrix
) {
}
