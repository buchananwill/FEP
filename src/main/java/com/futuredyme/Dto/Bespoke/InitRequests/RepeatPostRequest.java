package com.futuredyme.Dto.Bespoke.InitRequests;

public record RepeatPostRequest<T>(T postRequest, Integer count) {
}
