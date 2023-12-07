package com.futuredyme.Data.Generic.ServiceScheduling.Order;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RENAME TO: ServiceProductCycleSchemaOrder
 * */

@Entity
@Table(name = "service_product_cycle_order", uniqueConstraints = {
        @UniqueConstraint(name = "uc_id", columnNames = {"service_user_id"})
})
@NamedQueries({
        @NamedQuery(name = "ServiceProductCycleOrder.findByServiceUserId", query = "select s from ServiceProductCycleOrder s where s.serviceUser.id in :serviceUserIdSet")
})
@NamedEntityGraph(
        name = "graph.serviceProductCycleOrder",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "serviceProductCycleOrderItems", subgraph = "subgraph.serviceProductCycleOrderItems"),
                @NamedAttributeNode(value = "serviceUser", subgraph = "serviceUser.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.serviceProductCycleOrderItems",
                        attributeNodes = {
                                @NamedAttributeNode(value = "serviceProductCycleOrder"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                                @NamedAttributeNode(value = "preferencePosition"),
                                @NamedAttributeNode(value = "active"),
                                @NamedAttributeNode(value = "assignedCarouselOption")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceUser.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
public class ServiceProductCycleOrder {
    @Id
    private UUID id;
    // Generically speaking, an order for a service product.

    @OneToMany(mappedBy = "serviceProductCycleOrder", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "service_user_id")
    private UserPartyRole serviceUser;

    /**
     * Available exclusively for Hibernate.
     * */
    protected ServiceProductCycleOrder() {
    }

    /**
     * All native code instances must use this constructor to ensure UUID is set.
     * */
    public ServiceProductCycleOrder(@NotNull UserPartyRole serviceUser) {
        setId(UUID.randomUUID());
        this.serviceUser = serviceUser;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID electiveRankingId) {
        this.id = electiveRankingId;
    }

    public UserPartyRole getServiceUser() {
        return serviceUser;
    }

    public void setServiceUser(UserPartyRole serviceUser) {
        this.serviceUser = serviceUser;
    }

    public List<ServiceProductCycleOrderItem> getOrderItems() {
        return serviceProductCycleOrderItems;
    }

    /**
     * Cascades the final order of preferences to the entities in the list, ensuring they can be recalled correctly in this sequence.
     * */
    @PrePersist
    private void confirmSequencePositions() {
        serviceProductCycleOrderItems.forEach(elective -> {
            elective.setServiceProductCycleOrder(this);
            int indexOf = serviceProductCycleOrderItems.indexOf(elective);
            elective.setPreferencePosition(indexOf + 1);
        });
    }

    public List<ServiceProductCycleOrderItem> getListOfActiveElectives() {
        return serviceProductCycleOrderItems.stream().filter(ServiceProductCycleOrderItem::isActive).toList();
    }

    public Set<Carousel> getSubscribedCarousels() {
        return serviceProductCycleOrderItems.stream().map(ServiceProductCycleOrderItem::getAssignedCarousel).collect(Collectors.toSet());
    }
}
