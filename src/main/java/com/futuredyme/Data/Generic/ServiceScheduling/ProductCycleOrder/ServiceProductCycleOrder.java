package com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import jakarta.persistence.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RENAME TO: ServiceProductCycleSchemaOrder
 * */
@Entity
public class ServiceProductCycleOrder {
    @Id
    private UUID serviceProductCycleOrder;
    // Generically speaking, an order for a service product.

    @OneToMany(mappedBy = "serviceProductCycleOrder", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.EAGER)
    private List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems = new ArrayList<>();

    @OneToOne
    private UserPartyRole serviceUser;

    public ServiceProductCycleOrder() {
        setServiceProductCycleOrder(UUID.randomUUID());
    }

    public UUID getServiceProductCycleOrder() {
        return serviceProductCycleOrder;
    }

    public void setServiceProductCycleOrder(UUID electiveRankingId) {
        this.serviceProductCycleOrder = electiveRankingId;
    }

    public UserPartyRole getServiceUser() {
        return serviceUser;
    }

    public void setServiceUser(UserPartyRole serviceUser) {
        this.serviceUser = serviceUser;
    }

    public List<ServiceProductCycleOrderItem> getElectives() {
        return serviceProductCycleOrderItems;
    }

    public void setElectives(List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems) {
        this.serviceProductCycleOrderItems = serviceProductCycleOrderItems;
        serviceProductCycleOrderItems.sort(Comparator.comparing(ServiceProductCycleOrderItem::getPreferencePosition));
    }

    public boolean addCourse(ServiceProductCycleSchema electiveServiceProductCycleSchema) {


        boolean noneMatch = serviceProductCycleOrderItems.stream().noneMatch(elective -> elective.getserviceProductCycleSchema().equals(electiveServiceProductCycleSchema));

        if (noneMatch)  {
            ServiceProductCycleOrderItem serviceProductCycleOrderItem = new ServiceProductCycleOrderItem();
            serviceProductCycleOrderItem.setCourse(electiveServiceProductCycleSchema);
            serviceProductCycleOrderItem.setElectiveRanking(this);
            serviceProductCycleOrderItems.add(serviceProductCycleOrderItem);
            return true;
        } else return false;
    }

    @PrePersist
    private void confirmSequencePositions() {
        serviceProductCycleOrderItems.forEach(elective -> {
            elective.setElectiveRanking(this);
            int indexOf = serviceProductCycleOrderItems.indexOf(elective);
            elective.setPreferencePosition(indexOf);
        });
    }

    public boolean removeCourse(ServiceProductCycleSchema electiveSubject) {
        Optional<ServiceProductCycleOrderItem> any = serviceProductCycleOrderItems.stream().filter(elective -> elective.getserviceProductCycleSchema().equals(electiveSubject)).findAny();
        if (any.isEmpty()) {
            return false;
        } else {
            ServiceProductCycleOrderItem serviceProductCycleOrderItem = any.get();
            return serviceProductCycleOrderItems.remove(serviceProductCycleOrderItem);
        }
    }

    public List<ServiceProductCycleOrderItem> getListOfActiveElectives() {
        return serviceProductCycleOrderItems.stream().filter(ServiceProductCycleOrderItem::isActive).toList();
    }

    public boolean swapActiveElectives(int activeElectiveIndex, int inactiveElectiveIndex) {
        int size = serviceProductCycleOrderItems.size();
        if (activeElectiveIndex >= size || inactiveElectiveIndex >= size) {
            throw new IllegalArgumentException("Elective index out of range: " + size);
        }
        ServiceProductCycleOrderItem activeServiceProductCycleOrderItem = serviceProductCycleOrderItems.get(activeElectiveIndex);
        ServiceProductCycleOrderItem inactiveServiceProductCycleOrderItem = serviceProductCycleOrderItems.get(inactiveElectiveIndex);
        if (activeServiceProductCycleOrderItem.isActive() && !inactiveServiceProductCycleOrderItem.isActive()) {
            activeServiceProductCycleOrderItem.setActive(false);
            inactiveServiceProductCycleOrderItem.setActive(true);
            return true;
        }
        return false;

    }

    public Set<Carousel> getSubscribedCarousels() {
        return serviceProductCycleOrderItems.stream().map(ServiceProductCycleOrderItem::getAssignedCarousel).collect(Collectors.toSet());
    }
}
