package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * RENAME TO: ServiceProductCycleSchemaOrder
 * */

@Entity
@Table(name = "carousel_order", uniqueConstraints = {
        @UniqueConstraint(name = "uc_id", columnNames = {"user_role_id"}),
        @UniqueConstraint(name = "uc_carouselorder", columnNames = {"carousel_group_id", "user_role_id"})
})
@NamedQueries({
        @NamedQuery(name = "CarouselOrder.findByServiceUserId", query = "select s from CarouselOrder s where s.userRole.id in :serviceUserIdSet")
})
@NamedEntityGraph(
        name = CarouselOrder.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "carouselOrderItems", subgraph = "subgraph.carouselOrderItems"),
                @NamedAttributeNode(value = "userRole")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.carouselOrderItems",
                        attributeNodes = {
                                @NamedAttributeNode(value = "carouselOrder"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                                @NamedAttributeNode(value = "preferencePosition"),
                                @NamedAttributeNode(value = "active"),
                                @NamedAttributeNode(value = "assignedCarouselOption")
                        }
                ),

        }
)
@Audited
public class CarouselOrder implements CollectionEntity<CarouselOrder, CarouselOrderItem, WorkProjectSeriesSchema, UUID>, SelfSerializing<CarouselOrder, CarouselOrderDto, UUID> {

    public static final String CAMEL_CASE = "carouselOrder";
    public static final String GRAPH = "graph.carouselOrder";

    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "carousel_group_id", nullable = false)
    private CarouselGroup carouselGroup;

    @OneToMany(mappedBy = "carouselOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CarouselOrderItem> carouselOrderItems = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_role_id")
    private UserRole userRole;

    /**
     * Available exclusively for Hibernate.
     * */
    protected CarouselOrder() {
    }

    /**
     * All native code instances must use this constructor to ensure UUID is set.
     * */
    public CarouselOrder(@NotNull UserRole userRole) {
        setId(UUID.randomUUID());
        this.userRole = userRole;
        this.userRole.getCarouselOrders().add(this);
    }

    /**
     * Cascades the final order of preferences to the entities in the list, ensuring they can be recalled correctly in this sequence.
     * */
    @PrePersist
    private void confirmSequencePositions() {
        carouselOrderItems.forEach(elective -> {
            elective.setCarouselOrder(this);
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

    @Override
    public List<CarouselOrderItem> getIntersectionItems() {
        return getOrderItems();
    }

    @Override
    public CarouselOrderItem addItem(WorkProjectSeriesSchema referencedEntity) {
        CarouselOrderItem carouselOrderItem = new CarouselOrderItem(this, referencedEntity);
        carouselOrderItems.add(carouselOrderItem);
        return carouselOrderItem;
    }

    public List<CarouselOrderItem> getOrderItems() {
        return carouselOrderItems;
    }

    @Override
    public CarouselOrderDto convertToDto() {
        return new CarouselOrderDto(
                getId(),
                getOrderItems().stream().map(CarouselOrderItem::convertToDto).toList().stream().collect(Collectors.toMap(
                                CarouselOrderItemDto::getWorkProjectSeriesSchemaId,
                                Function.identity()
                        )),
                getUserRole().getId(),
                getCarouselGroup().getId()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID carouselOrderId) {
        this.id = carouselOrderId;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        this.carouselGroup = carouselGroup;
        List<CarouselOrder> carouselOrders = this.carouselGroup.getCarouselOrders();
        if (!carouselOrders.contains(this)) carouselOrders.add(this);
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }
}
