package com.futuredyme.Dto.Generic.Primary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.UuidIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

/**
 * DTO for {@link WorkSeriesSchemaBundle}
 */
@GenerateZodSchema
public class WorkSeriesSchemaBundleDto implements Serializable, Nameable, UuidIdentifiable, DtoWrapper<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleDto, UUID>, CollectionDto<WorkSeriesBundleItemDto, UUID> {
    private final UUID id;
    private final List<String> workProjectSeriesSchemaIds;
    private final List<WorkSeriesBundleItemDto> workSeriesBundleItems;
    private KnowledgeLevelDto knowledgeLevel;

    @Override
    public void setName(String name) {
        this.name = name;
    }

    private String name;

    public WorkSeriesSchemaBundleDto(
            UUID id,
            String name,
            List<String> workProjectSeriesSchemaIds,
            List<WorkSeriesBundleItemDto> workSeriesBundleItems,
            KnowledgeLevelDto knowledgeLevel) {
        this.id = id;
        this.name = name;
        this.workProjectSeriesSchemaIds = workProjectSeriesSchemaIds;
        this.workSeriesBundleItems = workSeriesBundleItems;
        this.knowledgeLevel = knowledgeLevel;
    }

    public UUID getId() {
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
                workSeriesSchemaBundleListEntry.getKey().getKnowledgeLevel().convertToDto()

        );
    }

    @NotNull
    public static List<String> getStrings(Function<? super WorkSchemaNode, ? extends List<WorkSeriesBundleItem>> workSeriesSchemaBundleListEntry) {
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
                workSeriesSchemaBundle.getKnowledgeLevel().convertToDto()
        );
    }

    public String getName() {
        return name;
    }

    @Override
    public WorkSeriesSchemaBundleDto unWrapDto() {
        return this;
    }


    // Todo: replace this with generic code (in the list entity handler?) that can create the dtos generically, or create the items without needing a dto for each one.
    @JsonIgnore
    @Override
    public List<WorkSeriesBundleItemDto> getItemDtoList() {
        Set<UUID> elementIdSet = getElementIdSet();
        List<WorkSeriesBundleItemDto> workSeriesBundleItemsFromDto = new ArrayList<>(getWorkSeriesBundleItems());
        if (elementIdSet.size() > workSeriesBundleItemsFromDto.size()) {
            Set<UUID> uuidSet = getWorkSeriesBundleItems().stream().map(WorkSeriesBundleItemDto::getIdEntityB).collect(Collectors.toSet());
            long tranisentIdCounter = TRANSIENT_ID_OFFSET;
            for (UUID uuid : elementIdSet) {
                if (!uuidSet.contains(uuid)) {
                    workSeriesBundleItemsFromDto.add(
                            new WorkSeriesBundleItemDto(
                                    tranisentIdCounter,
                                    1D,
                                    uuid,
                                    getId()
                            )
                    );
                    tranisentIdCounter++;
                }
            }
        }
        return workSeriesBundleItemsFromDto;
    }

    @JsonIgnore
    @Override
    public Set<UUID> getElementIdSet() {
        Set<UUID> uuidSet = workProjectSeriesSchemaIds.stream().map(UUID::fromString).collect(Collectors.toSet());
        Set<UUID> uuidSet2 = getWorkSeriesBundleItems().stream().map(WorkSeriesBundleItemDto::getIdEntityB).collect(Collectors.toSet());
        HashSet<UUID> all = new HashSet<>();
        all.addAll(uuidSet);
        all.addAll(uuidSet2);
        return all;
    }

    public List<WorkSeriesBundleItemDto> getWorkSeriesBundleItems() {
        return workSeriesBundleItems;
    }

    public KnowledgeLevelDto getKnowledgeLevel() {
        return knowledgeLevel;
    }
}