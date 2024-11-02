package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
@EqualsAndHashCode
public class AutoCarouselGroupOptionId {

    @Size(max = 255)
    @Column(name = "carousel_group_name")
    private String carouselGroupName;

    @Embedded
    private WorkProjectSeriesSchemaSummaryId workProjectSeriesSchemaSummary;
}
