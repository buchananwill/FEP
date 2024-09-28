package com.futuredyme.Entities.Interfaces;

public interface IColor {
    // Existing getters and setters
    short getRed();
    void setRed(short red);

    short getGreen();
    void setGreen(short green);

    short getBlue();
    void setBlue(short blue);

    float getAlpha();
    void setAlpha(float alpha);

    // New methods for copying values from another Color
    void setAll(IColor otherColor);

    void setRed(IColor otherColor);

    void setGreen(IColor otherColor);

    void setBlue(IColor otherColor);

    void setAlpha(IColor otherColor);
}
