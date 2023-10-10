package com.futuredyme.REST.AcademicScheduling.DTO;

public class ElectiveDTO {
    String courseDescription;
    Integer subscribers;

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
