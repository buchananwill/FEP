package com.futuredyme.Dto;

import java.util.List;
import java.util.Map;

public record HierarchyEnrollmentRequest(
        Long scheduleId,
        Map<Long, List<Long>> organizationIdToUserRoleIdList
) {
}
