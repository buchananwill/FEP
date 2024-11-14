package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.EntityViews.Party.CarouselOrderSummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link CarouselOrderSummary}
 */
@Getter
public final class CarouselOrderSummaryDto implements Serializable {

    public static final int NUMBER_OF_WPSS_VIEW_ID_ARGS = 4;
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long id;
    private final @Size(max = 255) String fName;
    private final @Size(max = 255) String lName;
    private final LocalDate dateOfBirth;
    private final String orderItems;
    private List<WorkProjectSeriesSchemaSummaryId> summaryIdCacheList = null;
    @Size(max = 255)
    private final String carouselGroupName;

    /**
     *
     */
    public CarouselOrderSummaryDto(
            Long id,
            @Size(max = 255) String fName,
            @Size(max = 255) String lName,
            LocalDate dateOfBirth,
            String orderItems, String carouselGroupName
    ) {
        this.id = id;
        this.fName = fName;
        this.lName = lName;
        this.dateOfBirth = dateOfBirth;
        this.orderItems = orderItems;
        this.carouselGroupName = carouselGroupName;
    }

    @JsonIgnore
    public List<WorkProjectSeriesSchemaSummaryId> getOrderItemWpssSummaryIdList() {
      if (summaryIdCacheList == null) {
        summaryIdCacheList = Arrays.stream(orderItems.split(";"))
                .map(str -> str.split("::"))
                .filter(arr -> arr.length == NUMBER_OF_WPSS_VIEW_ID_ARGS)
                .map(arr -> new WorkProjectSeriesSchemaSummaryId(arr[0], arr[1], arr[2], arr[3]))
                .toList();
      }
        return summaryIdCacheList;
    }


    @JsonIgnore
    public String getPersonString() {
        return fName + " " + lName + dateOfBirth.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fName, lName, dateOfBirth, orderItems);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (CarouselOrderSummaryDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.fName, that.fName) &&
                Objects.equals(this.lName, that.lName) &&
                Objects.equals(this.dateOfBirth, that.dateOfBirth) &&
                Objects.equals(this.orderItems, that.orderItems);
    }

    @Override
    public String toString() {
        return "CarouselOrderSummaryDto[" +
                "id=" + id + ", " +
                "fName=" + fName + ", " +
                "lName=" + lName + ", " +
                "dateOfBirth=" + dateOfBirth + ", " +
                "orderItems=" + orderItems + ']';
    }


}