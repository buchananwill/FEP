package com.futuredyme.Dto.mapping;

import org.mapstruct.*;
import com.futuredyme.Dto.Generic.Primary.ColorDto;
import com.futuredyme.Entities.ui.Color;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ColorMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "colorEmbeddable.red", target = "r")
    @Mapping(source = "colorEmbeddable.green", target = "g")
    @Mapping(source = "colorEmbeddable.blue", target = "b")
    @Mapping(source = "colorEmbeddable.alpha", target = "a")
    ColorDto toDto(Color color);



}
