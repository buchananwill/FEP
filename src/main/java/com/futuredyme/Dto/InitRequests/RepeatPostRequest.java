package com.futuredyme.Dto.InitRequests;

public record RepeatPostRequest<T>(T postRequest, Integer count) {
}
