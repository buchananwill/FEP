package com.futuredyme.Dto;

import com.futuredyme.Entities.Interfaces.HasName;

import java.util.List;

public interface HasParentNameStringList extends HasName {
    List<String> getParentNamesList();


}
