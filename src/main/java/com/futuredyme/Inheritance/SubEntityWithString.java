package com.futuredyme.Inheritance;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;


@Entity
@DiscriminatorValue("S")
public class SubEntityWithString extends SuperEntity{

    public SubEntityWithString() {
    }

    public String getSomeSubclassString() {
        return someSubclassString;
    }

    @Column(name = "some_subclass_string")
    private String someSubclassString;


    public void setSomeSubclassString(String someSubclassString) {
        this.someSubclassString = someSubclassString;
    }

    @Override
    public String getDataAsString() {
        return someSubclassString;
    }

    public SubEntityWithString(String someSubclassString) {
        this.someSubclassString = someSubclassString;
    }
}
