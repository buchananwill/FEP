package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.EducationScheduling.Boxes.BoxTools.OrganizationToBoxAssigner;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.EducationScheduling.Cycle.SchemaToFactoryConvertor;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GroundworksFromHierarchy implements Groundworks{

    private static final String normalSchema = "Normal Schema";
    private static final String carouselSchema = "Carousel Schema";

    private final Map<Organization, WorkSchemaNodeAssignment> organizationToBundleMap;

    private final OrganizationToBoxAssigner organizationToBoxAssigner;

    private final SchemaToFactoryConvertor schemaToFactoryConvertor;

    private final Map<KnowledgeLevel, List<Organization>> knowledgeLevelOrganizationListMap;

    private final Map<WorkProjectSeriesSchema, Carousel> workProjectSeriesSchemaCarouselMap;

    private final WorkTaskType carouselWorkTaskType;

    public GroundworksFromHierarchy(Map<Organization, WorkSchemaNodeAssignment> organizationToBundleMap, OrganizationToBoxAssigner organizationToBoxAssigner, CycleFactoryBuilder schemaToFactoryConvertor, Map<KnowledgeLevel, List<Organization>> knowledgeLevelOrganizationListMap, Map<WorkProjectSeriesSchema, Carousel> workProjectSeriesSchemaCarouselMap, WorkTaskType carouselWorkTaskType) {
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
        Map<Organization, NoOverlapDomainBox> organizationMultiLayerCycleBoxMap = new HashMap<>();
        for (Organization organization : organizations) {
            WorkSchemaNodeAssignment workSchemaNodeAssignment = organizationToBundleMap.get(organization);
            NoOverlapDomainBox noOverlapDomainBox = organizationToBoxAssigner.assignBox(organization);
            organizationMultiLayerCycleBoxMap.put(organization, noOverlapDomainBox);
            Map<String, List<WorkProjectSeriesSchema>> collect = new HashMap<>(); // workSchemaNodeAssignment.getWorkSchemaNode().getWorkSeriesBundleItems().stream().map(WorkSeriesBundleItem::getWorkProjectSeriesSchema).collect(Collectors.groupingBy(this::groupFactoryTypes));

            List<WorkProjectSeriesSchema> normalSchemas = collect.get(normalSchema);
            if (normalSchemas != null) {
                schemaToFactoryConvertor.convertNonCarouselSchemasToFactories(normalSchemas, noOverlapDomainBox);
            }

            List<WorkProjectSeriesSchema> carouselSchemas = collect.get(carouselSchema);
            if (carouselSchemas != null ){
                List<Carousel> carouselList = carouselSchemas.stream().map(workProjectSeriesSchemaCarouselMap::get).toList();
                schemaToFactoryConvertor.initCarouselFactories(carouselList, noOverlapDomainBox);
            }

        }
        for (Organization organization : organizations) {
            NoOverlapDomainBox noOverlapDomainBox = organizationMultiLayerCycleBoxMap.get(organization);
            noOverlapDomainBox.setOwner(organization);
            organization.getClosuresAsChild().stream()
                    .filter(c -> c.getDepth() == 1)
                    .map(OrganizationRelationship::getParent)
                    .map(organizationMultiLayerCycleBoxMap::get)
                    .forEach(box -> box.alignBox(noOverlapDomainBox));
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
