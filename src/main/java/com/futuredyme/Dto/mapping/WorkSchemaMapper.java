package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummaryId;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {WorkTypeMapper.class}
)
public interface WorkSchemaMapper {


    @Mapping(target = "deliveryAllocations", source = "deliveryAllocations", qualifiedByName = "mapDeliveryAllocations")
    WorkSchemaDto toDto(WorkSchema entity);


    WorkSchemaSummaryId toSummaryId(WorkSchema workSchema);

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