package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {WorkTaskTypeMapper.class}
)
public interface WorkProjectSeriesSchemaMapper {


    @Mapping(target = "deliveryAllocations", source = "deliveryAllocations", qualifiedByName = "mapDeliveryAllocations")
    WorkProjectSeriesSchemaDto toDto(WorkProjectSeriesSchema entity);


    WorkProjectSeriesSchemaSummaryId toSummaryId(WorkProjectSeriesSchema workProjectSeriesSchema);

    // Custom method to map delivery allocations
    @Named("mapDeliveryAllocations")
    default Map<Integer, DeliveryAllocationDto> mapDeliveryAllocations(List<DeliveryAllocation> deliveryAllocations) {
        return deliveryAllocations.stream()
                .map(DeliveryAllocation::convertToDto)
                .collect(Collectors.toMap(
                        DeliveryAllocationDto::deliveryAllocationSize,
                        Function.identity()
                ));
    }

//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    WorkProjectSeriesSchema partialUpdate(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto, @MappingTarget WorkProjectSeriesSchema workProjectSeriesSchema);
}