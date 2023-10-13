package com.futuredyme.REST.AcademicScheduling.DTO;

import java.util.ArrayList;
import java.util.List;

public class ElectiveDTO {
    String courseDescription;
    Integer subscribers;
    List<Integer> subscriberPartyIDs = new ArrayList<>();

    public ElectiveDTO() {
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }

    public Integer getSubscribers() {
        return subscribers;
    }

    public void setSubscribers(Integer subscribers) {
        this.subscribers = subscribers;
    }
}
