package com.futuredyme.Data.EducationScheduling.School;

public interface ResourceMonitor<C, R> {

    void yellowAlertResourceLimit(C consumer, int resourceSize);
    void redAlertResourceLimit(C consumer, R resource);
}
