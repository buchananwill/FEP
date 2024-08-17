package com.futuredyme.Dto.Interfaces;

import java.util.List;

public interface NestedDto<T> {

    List<T> getChildren();

}
