package com.futuredyme.Data.Domain.EducationScheduling.School;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.OrganizationToBoxAssigner;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.SchemaToFactoryConvertor;
import com.futuredyme.Data.Generic.CarouselScheduling.Carousel;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class GroundworksFromHierarchy implements Groundworks{

    private static final String normalSchema = "Normal Schema";
    private static final String carouselSchema = "Carousel Schema";

    private final Map<Organization, WorkSeriesBundleDelivery> organizationToBundleMap;

    private final OrganizationToBoxAssigner organizationToBoxAssigner;

    private final SchemaToFactoryConvertor schemaToFactoryConvertor;

    private final Map<KnowledgeLevel, List<Organization>> knowledgeLevelOrganizationListMap;

    private final Map<WorkProjectSeriesSchema, Carousel> workProjectSeriesSchemaCarouselMap;

    private final WorkTaskType carouselWorkTaskType;

    public GroundworksFromHierarchy(Map<Organization, WorkSeriesBundleDelivery> organizationToBundleMap, OrganizationToBoxAssigner organizationToBoxAssigner, CycleFactoryBuilder schemaToFactoryConvertor, Map<KnowledgeLevel, List<Organization>> knowledgeLevelOrganizationListMap, Map<WorkProjectSeriesSchema, Carousel> workProjectSeriesSchemaCarouselMap, WorkTaskType carouselWorkTaskType) {
        this.organizationToBundleMap = organizationToBundleMap;
        this.organizationToBoxAssigner = organizationToBoxAssigner;
        this.schemaToFactoryConvertor = schemaToFactoryConvertor;
        this.knowledgeLevelOrganizationListMap = knowledgeLevelOrganizationListMap;
        this.workProjectSeriesSchemaCarouselMap = workProjectSeriesSchemaCarouselMap;
        this.carouselWorkTaskType = carouselWorkTaskType;
    }

    @Override
    public void initializeAcademicLevel(KnowledgeLevel knowledgeLevel) {
        List<Organization> organizations = knowledgeLevelOrganizationListMap.get(knowledgeLevel);
        Map<Organization, MultiLayerCycleBox> organizationMultiLayerCycleBoxMap = new HashMap<>();
        for (Organization organization : organizations) {
            WorkSeriesBundleDelivery workSeriesBundleDelivery = organizationToBundleMap.get(organization);
            MultiLayerCycleBox multiLayerCycleBox = organizationToBoxAssigner.assignBox(organization);
            organizationMultiLayerCycleBoxMap.put(organization, multiLayerCycleBox);
            Map<String, List<WorkProjectSeriesSchema>> collect = workSeriesBundleDelivery.getSeriesSchemaBundle().getWorkSeriesBundleItems().stream().map(WorkSeriesBundleItem::getWorkProjectSeriesSchema).collect(Collectors.groupingBy(this::groupFactoryTypes));

            List<WorkProjectSeriesSchema> normalSchemas = collect.get(normalSchema);
            if (normalSchemas != null) {
                schemaToFactoryConvertor.convertNonCarouselSchemasToFactories(normalSchemas, multiLayerCycleBox);
            }

            List<WorkProjectSeriesSchema> carouselSchemas = collect.get(carouselSchema);
            if (carouselSchemas != null ){
                List<Carousel> carouselList = carouselSchemas.stream().map(workProjectSeriesSchemaCarouselMap::get).toList();
                schemaToFactoryConvertor.initCarouselFactories(carouselList, multiLayerCycleBox);
            }

        }
        for (Organization organization : organizations) {
            MultiLayerCycleBox multiLayerCycleBox = organizationMultiLayerCycleBoxMap.get(organization);
            multiLayerCycleBox.setOwner(organization);
            organization.getClosuresAsChild().stream()
                    .filter(c -> c.getDepth() == 1)
                    .map(OrganizationRelationship::getParent)
                    .map(organizationMultiLayerCycleBoxMap::get)
                    .forEach(box -> box.alignBox(multiLayerCycleBox));
        }
    }

    private String groupFactoryTypes(WorkProjectSeriesSchema workProjectSeriesSchema) {
        if (workProjectSeriesSchema.getWorkTaskType().getAllNodes().contains(carouselWorkTaskType)) {
            return carouselSchema;
        } else {
            return normalSchema;
        }
    }


}
