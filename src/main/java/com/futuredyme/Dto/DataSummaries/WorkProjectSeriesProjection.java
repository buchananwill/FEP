package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeDto;
import org.javatozod.GenerateZodSchema;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@GenerateZodSchema
public record WorkProjectSeriesProjection(
        WorkProjectSeriesSchemaDto workProjectSeriesSchema,
        List<WorkSchemaNodeDto> bundleItemDtoList,
        Map<Long, List<Long>> bundleItemAssignmentMap,
        List<CarouselOptionDto> carouselOptionDtoList,
        Map<Long, List<Long>> carouselOrderItemAssigneeMap
) {
    public static WorkProjectSeriesProjection extract(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto, Map<WorkSchemaNodeDto, List<Long>> bundleItemDtoToLongList, Map<CarouselOptionDto, List<Long>> carouselOptionDtoToLongList) {
        List<WorkSchemaNodeDto> bundleItemDtoList = bundleItemDtoToLongList.keySet().stream().sorted(Comparator.comparing(WorkSchemaNodeDto::getId)).toList();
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

    public Integer getMultiplier() {
        int directBundleAssignmentCount = (int) bundleItemAssignmentMap.values().stream().flatMap(List::stream).count();
        Integer carouselCount = carouselOrderItemAssigneeMap.values().stream()
                .map(List::size)
                .map(this::computeMultiplierViaBreakpoint)
                .reduce(Integer::sum)
                .orElse(0);
        return directBundleAssignmentCount + carouselCount;
    }

    private Integer computeMultiplierViaBreakpoint(Integer assigneeListSize) {
        return Math.round((float) Math.ceil((assigneeListSize / this.workProjectSeriesSchema.userToProviderRatio())));
    }
}
