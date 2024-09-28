package com.futuredyme.Entities.Interfaces;

import com.futuredyme.Entities.ui.Color;

public interface HasColorSettable extends HasColor {
    // Existing getters and setters
    Color setRed(short red);

    Color setGreen(short green);

    Color setBlue(short blue);

    Color setAlpha(float alpha);

    // New methods for copying values from another Color
    HasColorSettable setAll(HasColor otherColor);

    HasColorSettable setRed(HasColor otherColor);

    HasColorSettable setGreen(HasColor otherColor);

    HasColorSettable setBlue(HasColor otherColor);

    HasColorSettable setAlpha(HasColor otherColor);
}
