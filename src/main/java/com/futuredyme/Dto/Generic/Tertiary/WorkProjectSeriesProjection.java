package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record WorkProjectSeriesProjection(
        WorkProjectSeriesSchemaDto workProjectSeriesSchema,
        List<WorkSeriesBundleItemDto> bundleItemDtoList,
        Map<Long, List<Long>> bundleItemAssignmentList,
        List<CarouselOptionDto> carouselOptionDtoMap,
        Map<Long, List<Long>> carouselOrderItemAssigneeMap
) {
    public static WorkProjectSeriesProjection extract(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto, Map<WorkSeriesBundleItemDto, List<Long>> bundleItemDtoToLongList, Map<CarouselOptionDto, List<Long>> carouselOptionDtoToLongList) {
        List<WorkSeriesBundleItemDto> bundleItemDtoList = bundleItemDtoToLongList.keySet().stream().sorted(Comparator.comparing(WorkSeriesBundleItemDto::getId)).toList();
        Map<Long, List<Long>> bundleItemAssignmentListMap = bundleItemDtoToLongList.entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().getId(),
                Map.Entry::getValue
        ));
        List<CarouselOptionDto> carouselOptionDtoList = carouselOptionDtoToLongList.keySet().stream().sorted(Comparator.comparing(CarouselOptionDto::getId)).toList();
        Map<Long, List<Long>> carouselOrderItemAssigneeListMap = carouselOptionDtoToLongList.entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().getId(),
                Map.Entry::getValue
        ));

        return new WorkProjectSeriesProjection(
                workProjectSeriesSchemaDto,
                bundleItemDtoList,
                bundleItemAssignmentListMap,
                carouselOptionDtoList,
                carouselOrderItemAssigneeListMap
        );
    }
}
