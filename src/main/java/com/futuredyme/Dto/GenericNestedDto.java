package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.NestedDto;

import java.util.ArrayList;
import java.util.List;

public record GenericNestedDto<T>(T data, List<GenericNestedDto<T>> children) implements NestedDto<T> {
    @Override
    public T getData() {
        return data();
    }

    @Override
    public List<GenericNestedDto<T>> getChildren() {
        return new ArrayList<>(children());
    }

}
