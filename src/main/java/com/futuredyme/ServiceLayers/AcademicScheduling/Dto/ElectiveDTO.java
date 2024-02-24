package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import com.futuredyme.Utils.StringUtils;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@GenerateZodSchema
public class ElectiveDTO {
    // Carousel Option ID
    Integer id;
    // Carousel Ordinal
    Integer carouselOrdinal;
    // Generated at the point of extraction from the number of subscribers per carousel option.
    Integer electiveOrdinal;
    // Course UUID
    String courseId;
    // Course name
    String name;
    // Student User Role IDs
    List<Integer> subscriberUserRoleIds = new ArrayList<Integer>();
    public ElectiveDTO() {
    }

    @NotNull
    public static String getSubjectDescription(WorkTaskType mappedElement) {
        String string = mappedElement.getName();
        int indexOf = string.indexOf(": ")+1;
        String substring2 = string.substring(indexOf).replace("_", " ").trim();
        indexOf = substring2.indexOf(": ")+1;
        if (indexOf >= 0) {
            substring2 = substring2.substring(indexOf).trim();
        }
        if (substring2.equals("RS") || substring2.equals("GP")) return substring2;
        String trimmed = StringUtils.toTitleCase(substring2).trim();

        return trimmed;
    }

    public Integer getElectiveOrdinal() {
        return electiveOrdinal;
    }

    public void setElectiveOrdinal(Integer electiveOrdinal) {
        this.electiveOrdinal = electiveOrdinal;
    }

    public String getCourseId() {
        return courseId;
    }

    public ElectiveDTO setCourseId(String courseId) {
        this.courseId = courseId;
        return this;
    }

    public Integer getId() {
        return id;
    }

    public ElectiveDTO setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public ElectiveDTO setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
        return this;
    }

    public List<Integer> getSubscriberUserRoleIds() {
        return List.copyOf(subscriberUserRoleIds);
    }

    public ElectiveDTO setSubscriberUserRoleIds(List<Integer> subscriberUserRoleIds) {
        this.subscriberUserRoleIds = subscriberUserRoleIds;
        return this;
    }

    public void addSubscriber(Integer partyId) {
        if (!subscriberUserRoleIds.contains(partyId))
            subscriberUserRoleIds.add(partyId);

    }

    public void removeSubscriber(Long partyId) {
        subscriberUserRoleIds.remove(partyId);

    }

    public String getName() {
        return name;
    }

    public ElectiveDTO setName(String name) {
        this.name = name;
        return this;
    }

}
