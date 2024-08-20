package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.*;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WorkSchemaNodeGraphService extends AbstractGraphService<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> {


    private final WorkSchemaClosureRepository workSchemaClosureRepository;

    private final WorkSchemaNodeService workSchemaNodeService;

    private final WorkSchemaNodeBatchService workSchemaNodeBatchService;

    private final GenericClosureService<WorkSchemaNode> workSchemaNodeGenericClosureService;

    public WorkSchemaNodeGraphService(WorkSchemaClosureRepository workSchemaClosureRepository, WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeBatchService workSchemaNodeBatchService, GenericClosureService<WorkSchemaNode> workSchemaNodeGenericClosureService) {
        this.workSchemaClosureRepository = workSchemaClosureRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaNodeBatchService = workSchemaNodeBatchService;
        this.workSchemaNodeGenericClosureService = workSchemaNodeGenericClosureService;
    }

    @Override
    protected GenericClosureService<WorkSchemaNode> getGenericClosureService() {
        return workSchemaNodeGenericClosureService;
    }

    @Override
    protected Class<WorkSchemaNode> getEntityClass() {
        return WorkSchemaNode.class;
    }

    @Override
    protected Class<WorkSchemaClosure> getEntityClosureClass() {
        return WorkSchemaClosure.class;
    }

    @Override
    protected AbstractBaseService<WorkSchemaNode, WorkSchemaNodeDto, Long> getBaseService() {
        return workSchemaNodeService;
    }

    @Override
    protected AbstractBatchService<WorkSchemaNode, WorkSchemaNodeDto, Long> getBatchingService() {
        return workSchemaNodeBatchService;
    }

    @Override
    protected JpaRepository<WorkSchemaClosure, Long> getClosureRepository() {
        return this.workSchemaClosureRepository;
    }

    public GenericNestedNode<?> getNestedWorkSchemaNodeGraph(Long rootId) {
        WorkSchemaNode rootNode = workSchemaNodeService.getEntityById(rootId);
        DeliveryAllocationBase deliveryAllocationBase = getDeliveryAllocationBase(rootNode);
        return GenericNestedNode.wrap(deliveryAllocationBase);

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


}
