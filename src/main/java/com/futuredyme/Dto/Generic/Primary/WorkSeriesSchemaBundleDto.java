package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DTO for {@link WorkSeriesSchemaBundle}
 */
@GenerateZodSchema
public class WorkSeriesSchemaBundleDto implements Serializable, Nameable, LongIdentifiable, DtoWrapper<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleDto, Long>, CollectionDto<WorkSeriesBundleItemDto, UUID> {
    private final Long id;

    private final List<String> workProjectSeriesSchemaIds;
    private final List<WorkSeriesBundleItemDto> workSeriesBundleItems;
    private String knowledgeLevelName;
    private Long knowledgeLevelId;
    private Integer knowledgeLevelLevelOrdinal;

    @Override
    public void setName(String name) {
        this.name = name;
    }

    private String name;

    public WorkSeriesSchemaBundleDto(
            Long id,
            String name,
            List<String> workProjectSeriesSchemaIds,
            List<WorkSeriesBundleItemDto> workSeriesBundleItems,
            String knowledgeLevelName,
            Long knowledgeLevelId,
            Integer knowledgeLevelLevelOrdinal) {
        this.id = id;
        this.name = name;
        this.workProjectSeriesSchemaIds = workProjectSeriesSchemaIds;
        this.workSeriesBundleItems = workSeriesBundleItems;
        this.knowledgeLevelName = knowledgeLevelName;
        this.knowledgeLevelId = knowledgeLevelId;
        this.knowledgeLevelLevelOrdinal = knowledgeLevelLevelOrdinal;
    }

    public Long getId() {
        return id;
    }

    public List<String> getWorkProjectSeriesSchemaIds() {
        return workProjectSeriesSchemaIds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesSchemaBundleDto entity = (WorkSeriesSchemaBundleDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.workProjectSeriesSchemaIds, entity.workProjectSeriesSchemaIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, workProjectSeriesSchemaIds);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "workSeriesBundleItemWorkProjectSeriesSchemas = " + workProjectSeriesSchemaIds + ")";
    }

    public static WorkSeriesSchemaBundleDto extract(Map.Entry<WorkSeriesSchemaBundle, List<WorkSeriesBundleItem>> workSeriesSchemaBundleListEntry) {
        List<String> stringIdList = getStrings(workSeriesSchemaBundleListEntry.getValue());
        return new WorkSeriesSchemaBundleDto(
                workSeriesSchemaBundleListEntry.getKey().getId(),
                workSeriesSchemaBundleListEntry.getKey().getName(),
                stringIdList,
                workSeriesSchemaBundleListEntry.getValue().stream().map(item -> new WorkSeriesBundleItemDto(
                        item.getId(),
                        item.getPriorityFactor(),
                        item.getWorkProjectSeriesSchema().getId(),
                        item.getWorkSeriesSchemaBundle().getId()
                )).toList(),
                workSeriesSchemaBundleListEntry.getKey().getKnowledgeLevel().getName(),
                workSeriesSchemaBundleListEntry.getKey().getKnowledgeLevel().getId(),
                workSeriesSchemaBundleListEntry.getKey().getKnowledgeLevel().getLevelOrdinal()

        );
    }

    @NotNull
    public static List<String> getStrings(List<WorkSeriesBundleItem> workSeriesSchemaBundleListEntry) {
        return workSeriesSchemaBundleListEntry.stream()
                .map(WorkSeriesBundleItem::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getId).map(UUID::toString).toList();
    }

    public static WorkSeriesSchemaBundleDto extract(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        return new WorkSeriesSchemaBundleDto(
                workSeriesSchemaBundle.getId(),
                workSeriesSchemaBundle.getName(),
                getStrings(workSeriesSchemaBundle.getWorkSeriesBundleItems()),
                workSeriesSchemaBundle.getWorkSeriesBundleItems().stream().map(item -> new WorkSeriesBundleItemDto(
                        item.getId(),
                        item.getPriorityFactor(),
                        item.getWorkProjectSeriesSchema().getId(),
                        item.getWorkSeriesSchemaBundle().getId()
                )).toList(),
                workSeriesSchemaBundle.getKnowledgeLevel().getName(),
                workSeriesSchemaBundle.getKnowledgeLevel().getId(),
                workSeriesSchemaBundle.getKnowledgeLevel().getLevelOrdinal()
        );
    }

    public String getName() {
        return name;
    }

    @Override
    public WorkSeriesSchemaBundleDto unWrapDto() {
        return this;
    }

    @Override
    public List<WorkSeriesBundleItemDto> getItemDtoList() {
        return getWorkSeriesBundleItems();
    }

    @Override
    public Set<UUID> getElementIdSet() {
        return workProjectSeriesSchemaIds.stream().map(UUID::fromString).collect(Collectors.toSet());
    }

    public List<WorkSeriesBundleItemDto> getWorkSeriesBundleItems() {
        return workSeriesBundleItems;
    }

    public String getKnowledgeLevelName() {
        return knowledgeLevelName;
    }

    public Long getKnowledgeLevelId() {
        return knowledgeLevelId;
    }

    public Integer getKnowledgeLevelLevelOrdinal() {
        return knowledgeLevelLevelOrdinal;
    }
}