package com.futuredyme.REST.AcademicScheduling.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Utils.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ElectiveDTO {
    Long carouselId;
    Integer courseCarouselId;

    String uuid;
    String name;
    List<Long> subscriberPartyIDs = new ArrayList<Long>();

    public ElectiveDTO() {
    }

    @NotNull
    public static String getElectiveDescription(ServiceProductCycleSchema mappedElement) {
        String string = mappedElement.getServiceProductType().getName();
        int indexOf = string.indexOf(" ");
        String substring2 = string.substring(indexOf).replace("_", " ").trim();
        if (substring2.equals("RS") || substring2.equals("GP")) return substring2;
        String trimmed = StringUtils.toTitleCase(substring2).trim();

        return trimmed;
    }

    public String getUuid() {
        return uuid;
    }

    public ElectiveDTO setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    public Long getCarouselId() {
        return carouselId;
    }

    public ElectiveDTO setCarouselId(Long carouselId) {
        this.carouselId = carouselId;
        return this;
    }

    public Integer getCourseCarouselId() {
        return courseCarouselId;
    }

    public ElectiveDTO setCourseCarouselId(Integer courseCarouselId) {
        this.courseCarouselId = courseCarouselId;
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

    public String getName() {
        return name;
    }

    public ElectiveDTO setName(String name) {
        this.name = name;
        return this;
    }

}
