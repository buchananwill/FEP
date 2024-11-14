package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import jakarta.validation.constraints.Size;
import org.apache.commons.collections4.iterators.ArrayIterator;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/**
 * DTO for {@link com.futuredyme.EntityViews.Party.CarouselOrderSummary}
 */
public record CarouselOrderSummaryDto(Long id, @Size(max = 255) String fName, @Size(max = 255) String lName,
                                      String orderItems) implements Serializable {

  public static final int NUMBER_OF_WTT_VIEW_ID_ARGS = 3;

  @JsonIgnore
  public List<WorkTaskTypeViewId> getOrderItemWorkTaskTypeViewIdList() {
    return Arrays.stream(orderItems.split(";"))
            .map(str -> str.split("::"))
            .filter(arr -> arr.length == NUMBER_OF_WTT_VIEW_ID_ARGS)
            .map(arr -> new WorkTaskTypeViewId(arr[0], arr[1], arr[2]))
            .toList();
  }

}