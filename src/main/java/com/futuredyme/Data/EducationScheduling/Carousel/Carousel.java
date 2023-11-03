package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrderItem;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
public class Carousel {
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
            name = "carousel_course_combinations",
            joinColumns = @JoinColumn(name = "carousel_id"),
            inverseJoinColumns = @JoinColumn(name = "service_product_cycle_schema_id")
    )
    Set<ServiceProductCycleSchema> serviceProductCycleSchemas = new HashSet<>();
    @OneToMany(mappedBy = "assignedCarousel", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    Set<ServiceProductCycleOrderItem> subscribers = new HashSet<>();
    @Id
    @GeneratedValue
    private Long carouselId;
    private Integer carouselOrdinal;


    public ServiceProductGroup getServiceProductGroup() {
        return serviceProductGroup;
    }

    public void setServiceProductGroup(ServiceProductGroup serviceProductGroup) {
        this.serviceProductGroup = serviceProductGroup;
    }

    @ManyToOne
    private ServiceProductGroup serviceProductGroup;

    public Carousel() {
    }

    public Set<ServiceProductCycleOrderItem> getSubscribersPerCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        return subscribers.stream().filter(elective -> elective.getserviceProductCycleSchema().equals(serviceProductCycleSchema)).collect(Collectors.toSet());
    }

    public Long getCarouselId() {
        return carouselId;
    }

    public void setCarouselId(Long carouselId) {
        this.carouselId = carouselId;
    }

    public Set<ServiceProductCycleSchema> getCarouselCourses() {
        return serviceProductCycleSchemas;
    }

    public void setCarouselCourses(Set<ServiceProductCycleSchema> carouselCours) {
        this.serviceProductCycleSchemas = carouselCours;
    }

    public Set<ServiceProductCycleOrderItem> getSubscribers() {
        return subscribers;
    }

    public void setSubscribers(Set<ServiceProductCycleOrderItem> subscribers) {
        this.subscribers = subscribers;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
    }
}
