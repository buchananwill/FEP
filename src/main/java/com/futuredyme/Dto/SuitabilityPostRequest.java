package com.futuredyme.Dto;

import java.util.List;

public record SuitabilityPostRequest(
        WorkTaskTypeListMatrix workTaskTypeMatrix,
        List<String> roleTypeNames,
        Float rating) {

}
