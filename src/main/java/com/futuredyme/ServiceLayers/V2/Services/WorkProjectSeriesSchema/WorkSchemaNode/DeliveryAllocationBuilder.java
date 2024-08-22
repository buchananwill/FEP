package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.Bundle;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationBase;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationList;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.KnowledgeDomainGroup;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class DeliveryAllocationBuilder {

    private final WorkSchemaNode rootNode;

    public DeliveryAllocationBuilder(WorkSchemaNode rootNode) {
        this.rootNode = rootNode;
    }

    private @NotNull DeliveryAllocationBase getDeliveryAllocationBase(WorkSchemaNode rootNode) {
        switch (rootNode.getResolutionMode()) {
            case LEAF, CAROUSEL_OPTION -> {
                return this.createKnowledgeDomainGroup(rootNode.getWorkProjectSeriesSchema());
            } case CAROUSEL -> {
                return this.createCarouselKnowledgeDomainGroup(rootNode);
            } case CAROUSEL_GROUP -> {
                return this.createBundle(rootNode.getCarouselGroup());
            } case OPEN -> {
                return this.createBundle(rootNode);
            }
            default -> throw new UnsupportedOperationException();
        }
    }

    private Bundle createBundle(WorkSchemaNode rootNode) {
        List<DeliveryAllocationBase> list = rootNode.getClosureManager().getChildren(1)
                .stream().map(this::getDeliveryAllocationBase)
                .toList();
        return new Bundle(rootNode.getOrGenerateName(), list);
    }

    private Bundle createBundle(CarouselGroup carouselGroup) {
        List<? extends DeliveryAllocationBase> list = carouselGroup.getCarousels()
                .stream()
                .map(Carousel::getWorkSchemaNode)
                .map(this::createCarouselKnowledgeDomainGroup)
                .toList();
        String carouselGroupName = carouselGroup.getName();
        return new Bundle(carouselGroupName, list);

    }

    private KnowledgeDomainGroup createCarouselKnowledgeDomainGroup(WorkSchemaNode carouselNode) {
        Carousel carousel = carouselNode.getCarousel();
        List<DeliveryAllocationList> aggregateDeliveryAllocations;
        List<KnowledgeDomainDto> knowledgeDomainDtoList;
        if (carousel != null) {
            aggregateDeliveryAllocations = Carousel.getAggregateDeliveryAllocations(carousel.getWorkProjectSeriesSchemas());
            knowledgeDomainDtoList = Carousel.getKnowledgeDomainDtoList(carousel.getWorkProjectSeriesSchemas());
        } else {
            Map<WorkSchemaNodeTypes, List<WorkSchemaNode>> collect = carouselNode.getClosureManager()
                    .getChildren(1)
                    .stream()
                    .collect(Collectors.groupingBy(WorkSchemaNode::getResolutionMode));
            if (collect.size() > 1) {
                throw new UnsupportedOperationException("Not yet implemented generic carousels with anything other than leaf nodes");
            }
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemas = collect.get(WorkSchemaNodeTypes.LEAF)
                    .stream()
                    .map(WorkSchemaNode::getWorkProjectSeriesSchema)
                    .collect(Collectors.toSet());
            aggregateDeliveryAllocations = Carousel.getAggregateDeliveryAllocations(workProjectSeriesSchemas);
            knowledgeDomainDtoList = Carousel.getKnowledgeDomainDtoList(workProjectSeriesSchemas);

        }
        return new KnowledgeDomainGroup(knowledgeDomainDtoList, aggregateDeliveryAllocations);
    }

    private KnowledgeDomainGroup createKnowledgeDomainGroup(WorkProjectSeriesSchema workProjectSeriesSchema) {
        WorkTaskType workTaskType = workProjectSeriesSchema.getWorkTaskType();
        List<DeliveryAllocationList> list = workProjectSeriesSchema.getDeliveryAllocations()
                .stream().map(DeliveryAllocation::convertToAllocationLeafList)
                .map(DeliveryAllocationList::extract)
                .toList();
        return new KnowledgeDomainGroup(List.of(workTaskType.getKnowledgeDomain().convertToDto()), list);

    }

    public DeliveryAllocationBase build() {
        return getDeliveryAllocationBase(rootNode);
    }
}
