package com.futuredyme.Inheritance;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;


@Entity
@DiscriminatorValue("D")
public class SubEntityWithDouble extends SuperEntity{

    public SubEntityWithDouble() {
    }

    public Double getSomeSubclassDouble() {
        return someSubclassDouble;
    }

    @Column(name = "some_subclass_double")
    private Double someSubclassDouble;

    public void setSomeSubclassDouble(Double someSubclassDouble) {
        this.someSubclassDouble = someSubclassDouble;
    }

    public SubEntityWithDouble(Double someSubclassDouble) {
        this.someSubclassDouble = someSubclassDouble;
    }

    @Override
    public String getDataAsString() {
        return someSubclassDouble.toString();
    }
}
