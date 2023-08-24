package com.futuredyme.Data.People;

import com.futuredyme.Sandbox.YearGroup;

public class Student extends Person {

    public Student(String firstName, String lastName) {
        super(firstName, lastName);
    }

    private YearGroup currentYearGroup;

    public YearGroup getCurrentYearGroup() {
        return currentYearGroup;
    }

    public Student setCurrentYearGroup(YearGroup currentYearGroup) {
        this.currentYearGroup = currentYearGroup;
        return this;
    }
}
