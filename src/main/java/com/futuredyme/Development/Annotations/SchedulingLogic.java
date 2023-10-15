package com.futuredyme.Development.Annotations;

public class SchedulingLogic {

    public @interface SchedulingConstraint {
        String value() default "";
    }

    public @interface Assumption {
        String value() default "";
    }

}
