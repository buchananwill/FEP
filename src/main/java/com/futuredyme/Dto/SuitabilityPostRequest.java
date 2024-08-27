package com.futuredyme.Dto;

import java.util.List;

public record SuitabilityPostRequest(
        WorkTaskTypeMatrix workTaskTypeMatrix,
        List<String> roleTypes,
        Float rating) {

}
