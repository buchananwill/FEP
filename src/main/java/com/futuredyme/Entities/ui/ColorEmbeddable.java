package com.futuredyme.Entities.ui;

import com.futuredyme.Entities.Interfaces.HasColor;
import com.futuredyme.Entities.Interfaces.HasColorSettable;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Embeddable
public class ColorEmbeddable implements HasColorSettable {

    @Max(255)
    @Min(0)
    @Column(name = "red", nullable = false)
    private short red;

    @Max(255)
    @Min(0)
    @Column(name = "green", nullable = false)
    private short green;

    @Max(255)
    @Min(0)
    @Column(name = "blue", nullable = false)
    private short blue;

    @Max(255)
    @Min(0)
    @Column(name = "alpha", nullable = false)
    private short alpha;

    // Constructors
    public ColorEmbeddable() {}

    public ColorEmbeddable(short red, short green, short blue, short alpha) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
    }

    // Implementing IColor methods
    @Override
    public short getRed() {
        return red;
    }

    @Override
    public Color setRed(short red) {
        this.red = red;
        return null;
    }

    @Override
    public short getGreen() {
        return green;
    }

    @Override
    public Color setGreen(short green) {
        this.green = green;
        return null;
    }

    @Override
    public short getBlue() {
        return blue;
    }

    @Override
    public Color setBlue(short blue) {
        this.blue = blue;
        return null;
    }

    @Override
    public short getAlpha() {
        return alpha;
    }

    @Override
    public Color setAlpha(short alpha) {
        this.alpha = alpha;
        return null;
    }

    // Method to set all values from another Color instance
    public void setAll(ColorEmbeddable otherColorEmbeddable) {
        this.red = otherColorEmbeddable.getRed();
        this.green = otherColorEmbeddable.getGreen();
        this.blue = otherColorEmbeddable.getBlue();
        this.alpha = otherColorEmbeddable.getAlpha();
    }

    // Overloaded methods to set individual color components from another Color instance
    public void setRed(ColorEmbeddable otherColorEmbeddable) {
        this.red = otherColorEmbeddable.getRed();
    }

    public void setGreen(ColorEmbeddable otherColorEmbeddable) {
        this.green = otherColorEmbeddable.getGreen();
    }

    public void setBlue(ColorEmbeddable otherColorEmbeddable) {
        this.blue = otherColorEmbeddable.getBlue();
    }

    public void setAlpha(ColorEmbeddable otherColorEmbeddable) {
        this.alpha = otherColorEmbeddable.getAlpha();
    }

    // toString(), equals(), and hashCode() methods can remain the same
    @Override
    public String toString() {
        return String.format("rgba(%d, %d, %d, %.2f)", red, green, blue, alpha);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ColorEmbeddable colorEmbeddable = (ColorEmbeddable) o;
        return red == colorEmbeddable.red && green == colorEmbeddable.green && blue == colorEmbeddable.blue && Float.compare(colorEmbeddable.alpha, alpha) == 0;
    }

    @Override
    public int hashCode() {
        int result = Short.hashCode(red);
        result = 31 * result + Short.hashCode(green);
        result = 31 * result + Short.hashCode(blue);
        result = 31 * result + Float.hashCode(alpha);
        return result;
    }

    // Method to set all values from another IColor instance
    @Override
    public ColorEmbeddable setAll(HasColor otherColor) {
        this.red = otherColor.getRed();
        this.green = otherColor.getGreen();
        this.blue = otherColor.getBlue();
        this.alpha = otherColor.getAlpha();
        return this;
    }

    // Overloaded methods to set individual color components from another IColor instance
    @Override
    public ColorEmbeddable setRed(HasColor otherColor) {
        this.red = otherColor.getRed();
        return this;
    }

    @Override
    public ColorEmbeddable setGreen(HasColor otherColor) {
        this.green = otherColor.getGreen();
        return this;
    }

    @Override
    public ColorEmbeddable setBlue(HasColor otherColor) {
        this.blue = otherColor.getBlue();
        return this;
    }

    @Override
    public ColorEmbeddable setAlpha(HasColor otherColor) {
        this.alpha = otherColor.getAlpha();
        return this;
    }

}

