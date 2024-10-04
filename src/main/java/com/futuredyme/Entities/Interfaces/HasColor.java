package com.futuredyme.Entities.Interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface HasColor {

    @JsonIgnore
    short getRed();
    @JsonIgnore
    short getGreen();
    @JsonIgnore
    short getBlue();
    @JsonIgnore
    float getAlpha();

}
