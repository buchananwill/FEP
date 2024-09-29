package com.futuredyme.Dto.Generic.Primary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.HasColor;
import com.futuredyme.Entities.ui.Color;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link Color}
 */
@GenerateZodSchema
public record ColorDto(
        Long id,
        short r,
        short g,
        short b,
        float a,
        String name
) implements Serializable, DtoWrapper<Color, ColorDto, Long>, HasColor {

  public static ColorDto extract(Color color) {
    return new ColorDto(
            color.getId(),
            color.getRed(),
            color.getGreen(),
            color.getBlue(),
            color.getAlpha(),
            color.getName()
    );
  }

  @Override
  public ColorDto unWrapDto() {
    return this;
  }

  public Color toEntity() {
    return new Color(this);
  }

  @Override
  public Long getId() {
    return id();
  }

  public String getName() {
    return name();
  }

  @Override
  @JsonIgnore
  public short getRed() {
    return r();
  }

  @Override
  @JsonIgnore
  public short getGreen() {
    return g();
  }

  @Override
  @JsonIgnore
  public short getBlue() {
    return b();
  }

  @Override
  @JsonIgnore
  public float getAlpha() {
    return a();
  }
}