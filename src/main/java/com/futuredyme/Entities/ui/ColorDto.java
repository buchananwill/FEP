package com.futuredyme.Entities.ui;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.HasColor;

import java.io.Serializable;

/**
 * DTO for {@link Color}
 */
public record ColorDto(
        Long id,
        short red,
        short green,
        short blue,
        float alpha,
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

  @Override
  public short getRed() {
    return red();
  }

  @Override
  public short getGreen() {
    return green();
  }

  @Override
  public short getBlue() {
    return blue();
  }

  @Override
  public float getAlpha() {
    return alpha();
  }
}