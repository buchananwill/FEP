package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.EducationScheduling.Boxes.BoxTools.OrganizationToBoxAssigner;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.EducationScheduling.Cycle.SchemaToFactoryConvertor;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroundworksFromHierarchy implements Groundworks{

    private final Map<Organization, WorkSchemaNodeAssignment> organizationToBundleMap;

    private final OrganizationToBoxAssigner organizationToBoxAssigner;

    private final SchemaToFactoryConvertor schemaToFactoryConvertor;

    private final Map<KnowledgeLevel, List<Organization>> knowledgeLevelOrganizationListMap;

    public GroundworksFromHierarchy(Map<Organization, WorkSchemaNodeAssignment> organizationToBundleMap, OrganizationToBoxAssigner organizationToBoxAssigner, CycleFactoryBuilder schemaToFactoryConvertor, Map<KnowledgeLevel, List<Organization>> knowledgeLevelOrganizationListMap, Map<WorkProjectSeriesSchema, Carousel> workProjectSeriesSchemaCarouselMap, WorkTaskType carouselWorkTaskType) {
        this.organizationToBundleMap = organizationToBundleMap;
        this.organizationToBoxAssigner = organizationToBoxAssigner;
        this.schemaToFactoryConvertor = schemaToFactoryConvertor;
        this.knowledgeLevelOrganizationListMap = knowledgeLevelOrganizationListMap;
    }

    @Override
    public void initializeAcademicLevel(KnowledgeLevel knowledgeLevel) {
        List<Organization> organizations = knowledgeLevelOrganizationListMap.get(knowledgeLevel);
        Map<Organization, NoOverlapDomainBox> organizationMultiLayerCycleBoxMap = new HashMap<>();
        for (Organization organization : organizations) {
            WorkSchemaNodeAssignment workSchemaNodeAssignment = organizationToBundleMap.get(organization);
            NoOverlapDomainBox noOverlapDomainBox = organizationToBoxAssigner.assignBox(organization);
            organizationMultiLayerCycleBoxMap.put(organization, noOverlapDomainBox);
            List<WorkSchemaNodeTaskSource> taskSourceList = workSchemaNodeAssignment.getWorkSchemaNode().resolve(schemaToFactoryConvertor::convert, true);

            taskSourceList.forEach(ts -> ts.setBoxToConstrainCycle(noOverlapDomainBox));
            schemaToFactoryConvertor.registerBoxWithTaskSources(noOverlapDomainBox, taskSourceList);

        }
        for (Organization organization : organizations) {
            NoOverlapDomainBox noOverlapDomainBox = organizationMultiLayerCycleBoxMap.get(organization);
            noOverlapDomainBox.setOwner(organization);
            organization.getClosuresAsChild().stream()
                    .filter(c -> c.getDepth() == 1)
                    .map(OrganizationRelationship::getParent)
                    .map(organizationMultiLayerCycleBoxMap::get)
                    .forEach(box -> box.registerChild(noOverlapDomainBox));
        }
    }




}
