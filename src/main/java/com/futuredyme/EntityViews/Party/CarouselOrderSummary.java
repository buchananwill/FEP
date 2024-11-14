package com.futuredyme.EntityViews.Party;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.LocalDate;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "carousel_order_summaries", schema = "org_example")
public class CarouselOrderSummary {
    @Id
    @Column(name = "id")
    private Long id;

    @Size(max = 255)
    @Column(name = "f_name")
    private String fName;

    @Size(max = 255)
    @Column(name = "l_name")
    private String lName;

    @Column(name = "order_items", length = Integer.MAX_VALUE)
    private String orderItems;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Size(max = 255)
    @Column(name = "carousel_group_name")
    private String carouselGroupName;

}