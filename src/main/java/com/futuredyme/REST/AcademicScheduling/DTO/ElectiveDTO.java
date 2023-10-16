package com.futuredyme.REST.AcademicScheduling.DTO;

import java.util.ArrayList;
import java.util.List;

public class ElectiveDTO {
    String courseDescription;
    Integer subscribers = 0;
    List<Long> subscriberPartyIDs = new ArrayList<Long>();

    public ElectiveDTO() {
    }

    public List<Long> getSubscriberPartyIDs() {
        return List.copyOf(subscriberPartyIDs);
    }

    public void setSubscriberPartyIDs(List<Long> subscriberPartyIDs) {
        this.subscriberPartyIDs = subscriberPartyIDs;
        subscribers = subscriberPartyIDs.size();
    }

    public void addSubscriber(Long partyId) {
        if (!subscriberPartyIDs.contains(partyId))
            subscriberPartyIDs.add(partyId);
        subscribers = subscriberPartyIDs.size();
    }

    public void removeSubscriber(Integer partyId) {
        subscriberPartyIDs.remove(partyId);
        subscribers = subscriberPartyIDs.size();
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
