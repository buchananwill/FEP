package com.futuredyme.Dto.Interfaces;

import java.util.List;

public interface NestedDto<T> {

    T getData();

    List<? extends NestedDto<T>> getChildren();

}
