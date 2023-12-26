package com.futuredyme.GenericData.CarouselScheduling;

import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RENAME TO: ServiceProductCycleSchemaOrder
 * */

@Entity
@Table(name = "carousel_order", uniqueConstraints = {
        @UniqueConstraint(name = "uc_id", columnNames = {"service_user_id"})
})
@NamedQueries({
        @NamedQuery(name = "CarouselOrder.findByServiceUserId", query = "select s from CarouselOrder s where s.serviceUser.id in :serviceUserIdSet")
})
@NamedEntityGraph(
        name = "graph.serviceProductCycleOrder",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "carouselOrderItems", subgraph = "subgraph.carouselOrderItems"),
                @NamedAttributeNode(value = "serviceUser", subgraph = "serviceUser.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.carouselOrderItems",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carouselOrder"),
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
public class CarouselOrder {
    @Id
    private UUID id;
    // Generically speaking, an order for a service product.

    @OneToMany(mappedBy = "carouselOrder", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private List<CarouselOrderItem> carouselOrderItems = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "service_user_id")
    private UserPartyRole serviceUser;

    /**
     * Available exclusively for Hibernate.
     * */
    protected CarouselOrder() {
    }

    /**
     * All native code instances must use this constructor to ensure UUID is set.
     * */
    public CarouselOrder(@NotNull UserPartyRole serviceUser) {
        setId(UUID.randomUUID());
        this.serviceUser = serviceUser;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID electiveRankingId) {
        this.id = electiveRankingId;
    }

    public UserPartyRole getUserPartyRole() {
        return serviceUser;
    }

    public void setServiceUser(UserPartyRole serviceUser) {
        this.serviceUser = serviceUser;
    }

    public List<CarouselOrderItem> getOrderItems() {
        return carouselOrderItems;
    }

    /**
     * Cascades the final order of preferences to the entities in the list, ensuring they can be recalled correctly in this sequence.
     * */
    @PrePersist
    private void confirmSequencePositions() {
        carouselOrderItems.forEach(elective -> {
            elective.setServiceProductCycleOrder(this);
            int indexOf = carouselOrderItems.indexOf(elective);
            elective.setPreferencePosition(indexOf + 1);
        });
    }

    public List<CarouselOrderItem> getListOfActiveElectives() {
        return carouselOrderItems.stream().filter(CarouselOrderItem::isActive).toList();
    }

    public Set<Carousel> getSubscribedCarousels() {
        return carouselOrderItems.stream().map(CarouselOrderItem::getAssignedCarousel).collect(Collectors.toSet());
    }
}
