package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.Bundle;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.DeliveryAllocationList;
import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.KnowledgeDomainGroup;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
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

public class BundleBuilder {

    private final WorkSchemaNode rootNode;

    public BundleBuilder(WorkSchemaNode rootNode) {
        this.rootNode = rootNode;
    }

    private @NotNull List<KnowledgeDomainGroup<DeliveryAllocationList>> getChildren(WorkSchemaNode node) {
        switch (node.getResolutionMode()) {
            case LEAF, CAROUSEL_OPTION -> {
                return List.of(this.createKnowledgeDomainGroup(node.getWorkProjectSeriesSchema()));
            } case CAROUSEL -> {
                return List.of(this.createCarouselKnowledgeDomainGroup(node));
            } case CAROUSEL_GROUP -> {
                return getKnowledgeDomainGroups(node.getCarouselGroup());
            } case OPEN -> {
                return getKnowledgeDomainGroups(node);
            }
            default -> throw new UnsupportedOperationException();
        }
    }

    private Bundle<DeliveryAllocationList> createBundle(WorkSchemaNode rootNode) {
        List<KnowledgeDomainGroup<DeliveryAllocationList>> list = getKnowledgeDomainGroups(rootNode);
        return new Bundle<>(rootNode.getOrGenerateName(), list, rootNode.getOrGenerateName());
    }

    private @NotNull List<KnowledgeDomainGroup<DeliveryAllocationList>> getKnowledgeDomainGroups(WorkSchemaNode rootNode) {
        return rootNode.getClosureManager().getChildren(1)
                .stream()
                .map(this::getChildren)
                .flatMap(List::stream)
                .toList();
    }

    private Bundle<DeliveryAllocationList> createBundle(CarouselGroup carouselGroup) {
        List<KnowledgeDomainGroup<DeliveryAllocationList>> list = getKnowledgeDomainGroups(carouselGroup);
        String carouselGroupName = carouselGroup.getName();
        return new Bundle<>(carouselGroupName, list, carouselGroupName);

    }

    private @NotNull List<KnowledgeDomainGroup<DeliveryAllocationList>> getKnowledgeDomainGroups(CarouselGroup carouselGroup) {
        return carouselGroup.getCarousels()
                .stream()
                .map(Carousel::getWorkSchemaNode)
                .map(this::createCarouselKnowledgeDomainGroup)
                .toList();
    }

    private KnowledgeDomainGroup<DeliveryAllocationList> createCarouselKnowledgeDomainGroup(WorkSchemaNode carouselNode) {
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
        return new KnowledgeDomainGroup<>(KnowledgeDomainGroup.createId(knowledgeDomainDtoList), knowledgeDomainDtoList, aggregateDeliveryAllocations);
    }

    private KnowledgeDomainGroup<DeliveryAllocationList> createKnowledgeDomainGroup(WorkProjectSeriesSchema workProjectSeriesSchema) {
        WorkTaskType workTaskType = workProjectSeriesSchema.getWorkTaskType();
        List<DeliveryAllocationList> list = workProjectSeriesSchema.getDeliveryAllocations()
                .stream().map(DeliveryAllocation::convertToAllocationLeafList)
                .map(DeliveryAllocationList::extract)
                .toList();
        List<KnowledgeDomainDto> knowledgeDomainDtos = List.of(workTaskType.getKnowledgeDomain().convertToDto());
        return new KnowledgeDomainGroup<>(KnowledgeDomainGroup.createId(knowledgeDomainDtos), knowledgeDomainDtos, list);

    }

    public Bundle<DeliveryAllocationList> build() {
        WorkSchemaNodeTypes resolutionMode = rootNode.getResolutionMode();
        Bundle<DeliveryAllocationList> bundle;
        if (resolutionMode.equals(WorkSchemaNodeTypes.CAROUSEL_GROUP)) {
            bundle = createBundle(rootNode.getCarouselGroup());
        } else if (resolutionMode.equals(WorkSchemaNodeTypes.OPEN)) {
            bundle = createBundle(rootNode);
        } else throw new IllegalArgumentException("Only supporting bundles.");
        bundle.normalizePaths(null, null);
        return bundle;
    }
}
