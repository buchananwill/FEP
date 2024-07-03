package com.futuredyme.Dto.Bespoke.InitRequests;

import java.util.Map;

public record BulkRepeatPostRequest<T>(Map<String, RepeatPostRequest<T>> repeatPostRequestMap) {
}
