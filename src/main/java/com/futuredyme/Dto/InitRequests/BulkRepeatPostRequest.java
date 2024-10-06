package com.futuredyme.Dto.InitRequests;

import java.util.Map;

public record BulkRepeatPostRequest<T>(Map<String, RepeatPostRequest<T>> repeatPostRequestMap) {
}
