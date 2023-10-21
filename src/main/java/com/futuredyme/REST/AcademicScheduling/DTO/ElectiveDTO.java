package com.futuredyme.REST.AcademicScheduling.DTO;

import java.util.ArrayList;
import java.util.List;

public class ElectiveDTO {
    Integer carouselId;
    String courseID;
    String courseDescription;
    List<Long> subscriberPartyIDs = new ArrayList<Long>();
    public ElectiveDTO() {
    }

    public Integer getCarouselId() {
        return carouselId;
    }

    public ElectiveDTO setCarouselId(Integer carouselId) {
        this.carouselId = carouselId;
        return this;
    }

    public String getCourseID() {
        return courseID;
    }

    public ElectiveDTO setCourseID(String courseID) {
        this.courseID = courseID;
        return this;
    }

    public List<Long> getSubscriberPartyIDs() {
        return List.copyOf(subscriberPartyIDs);
    }

    public ElectiveDTO setSubscriberPartyIDs(List<Long> subscriberPartyIDs) {
        this.subscriberPartyIDs = subscriberPartyIDs;
        return this;
    }

    public void addSubscriber(Long partyId) {
        if (!subscriberPartyIDs.contains(partyId))
            subscriberPartyIDs.add(partyId);

    }

    public void removeSubscriber(Long partyId) {
        subscriberPartyIDs.remove(partyId);

    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public ElectiveDTO setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
        return this;
    }

}
