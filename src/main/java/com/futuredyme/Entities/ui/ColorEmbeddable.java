package com.futuredyme.Entities.ui;

import com.futuredyme.Entities.Interfaces.IColor;
import jakarta.persistence.*;

@Embeddable
public class ColorEmbeddable implements IColor {

    @Column(name = "red", nullable = false)
    private short red;

    @Column(name = "green", nullable = false)
    private short green;

    @Column(name = "blue", nullable = false)
    private short blue;

    @Column(name = "alpha", nullable = false)
    private float alpha;

    // Constructors
    public ColorEmbeddable() {}

    public ColorEmbeddable(short red, short green, short blue, float alpha) {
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
    public void setRed(short red) {
        this.red = red;
    }

    @Override
    public short getGreen() {
        return green;
    }

    @Override
    public void setGreen(short green) {
        this.green = green;
    }

    @Override
    public short getBlue() {
        return blue;
    }

    @Override
    public void setBlue(short blue) {
        this.blue = blue;
    }

    @Override
    public float getAlpha() {
        return alpha;
    }

    @Override
    public void setAlpha(float alpha) {
        this.alpha = alpha;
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
    public void setAll(IColor otherColor) {
        this.red = otherColor.getRed();
        this.green = otherColor.getGreen();
        this.blue = otherColor.getBlue();
        this.alpha = otherColor.getAlpha();
    }

    // Overloaded methods to set individual color components from another IColor instance
    @Override
    public void setRed(IColor otherColor) {
        this.red = otherColor.getRed();
    }

    @Override
    public void setGreen(IColor otherColor) {
        this.green = otherColor.getGreen();
    }

    @Override
    public void setBlue(IColor otherColor) {
        this.blue = otherColor.getBlue();
    }

    @Override
    public void setAlpha(IColor otherColor) {
        this.alpha = otherColor.getAlpha();
    }

}

