package com.futuredyme.REST.AcademicScheduling.DTO;

import jakarta.persistence.criteria.CriteriaBuilder;

import java.util.ArrayList;
import java.util.List;

public class ElectiveDTO {
    String courseDescription;
    Integer subscribers = 0;

    public List<Integer> getSubscriberPartyIDs() {
        return List.copyOf(subscriberPartyIDs);
    }

    public void setSubscriberPartyIDs(List<Integer> subscriberPartyIDs) {
        this.subscriberPartyIDs = subscriberPartyIDs;
        subscribers = subscriberPartyIDs.size();
    }

    public void addSubscriber(Integer partyId) {
        if (!subscriberPartyIDs.contains(partyId))
            subscriberPartyIDs.add(partyId);
        subscribers = subscriberPartyIDs.size();
    }

    public void removeSubscriber(Integer partyId) {
        subscriberPartyIDs.remove(partyId);
        subscribers = subscriberPartyIDs.size();
    }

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
