package com.futuredyme.ServiceLayers.Dto.Bespoke;

import org.javatozod.GenerateZodSchema;

/**
 * 0: Main Cell Item
 * 1: Left-Bottom corner
 * 2: Right-Bottom corner
 * */
@GenerateZodSchema
public class ScheduleCellDTO {
    String principalValue;
    String leftBottom;
    String rightBottom;

    public ScheduleCellDTO() {
    }

    public String getPrincipalValue() {
        return principalValue;
    }

    public void setPrincipalValue(String principalValue) {
        this.principalValue = principalValue;
    }

    public String getLeftBottom() {
        return leftBottom;
    }

    public void setLeftBottom(String leftBottom) {
        this.leftBottom = leftBottom;
    }

    public String getRightBottom() {
        return rightBottom;
    }

    public void setRightBottom(String rightBottom) {
        this.rightBottom = rightBottom;
    }
}
