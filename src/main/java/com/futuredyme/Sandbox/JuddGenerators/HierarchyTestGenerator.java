package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Domain.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesDelivery;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchemaRepository;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@org.springframework.stereotype.Component
@Profile("init-judd")
public class HierarchyTestGenerator implements Consumer<Session> {

    private static String workbookPath = "D:\\Coding\\FEP\\Other Resources\\organization hierarchy.xlsx";

    private final Logger logger = LoggerFactory.getLogger(HierarchyTestGenerator.class);

    private XssfReadWrite workbookReader;
    private Map<String, Organization> organizationMap;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;


    public HierarchyTestGenerator(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {

        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Override
    public void accept(Session session) {
        try {
            workbookReader = XssfReadWrite.openWorkBook(workbookPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        OrganizationType studentGroupType = Find.findUniquelyNamedEntityByName(session, PartyTypes.STUDENT_USER_ROLE_NAME, OrganizationType.class);
        OrganizationType yearGroupCohort = Find.findUniquelyNamedEntityByName(session, PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME, OrganizationType.class);
        PartyRelationshipType memberShip = Find.findUniquelyNamedEntityByName(session, PartyTypes.MEMBERSHIP_RELATIONSHIP_TYPE_NAME, PartyRelationshipType.class);

        organizationMap = new HashMap<>();
        List<List<String>> allRowsAsStrings = workbookReader.getAllRowsAsStrings(0);
        int size = allRowsAsStrings.size();

        List<String> organizationNames = new ArrayList<>();



        for (int i = 1; i < size; i++) {
            String s = allRowsAsStrings.get(i).get(0);
            organizationMap.put(s, new Organization(s, studentGroupType));
            organizationNames.add(s);
        }
        organizationMap.values().forEach(session::persist);

        for (int i = 1; i < size; i++) {

            String orgName = organizationNames.get(i-1);
            String membershipList = allRowsAsStrings.get(i).get(1);

            if (membershipList == null || membershipList.isEmpty()) continue;
            List<String> parentOrgList = getList(membershipList);

            Organization organization = organizationMap.get(orgName);

            for (String parentOrg : parentOrgList) {
                Organization parent = organizationMap.get(parentOrg);
                organization.attachToParent(parent);
            }






        }

        organizationMap.values().stream().map(Organization::getAllClosures).flatMap(List::stream).forEach(session::persist);

        List<List<String>> allRowsAsStrings1 = workbookReader.getAllRowsAsStrings(1);
        List<String> list = allRowsAsStrings1.stream().map(l -> l.get(0)).toList();

        Map<String, WorkProjectSeriesSchema> nameToSchemaMap = Find.findWorkProjectSchemasByName(session, new HashSet<>(list)).stream().collect(Collectors.toMap(
                WorkProjectSeriesSchema::getName,
                workProjectSeriesSchema -> workProjectSeriesSchema
        ));

        List<WorkProjectSeriesDelivery> deliveries = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            WorkProjectSeriesSchema workProjectSeriesSchema = nameToSchemaMap.get(list.get(i));
            AllocationType allocationType = workProjectSeriesSchema.getAllocationType();
            switch (allocationType) {
                case INDEPENDENT -> {
                    for (int j = 0; j < 6; j++) {
                        String s = organizationNames.get(j);
                        Organization organization = organizationMap.get(s);
                        WorkProjectSeriesDelivery workProjectSeriesDelivery = new WorkProjectSeriesDelivery(organization, workProjectSeriesSchema);
                        deliveries.add(workProjectSeriesDelivery);
                    }
                }
                case YEAR_GROUP -> {
                    String s = organizationNames.get(organizationNames.size() - 1);
                    Organization organization = organizationMap.get(s);
                    deliveries.add(new WorkProjectSeriesDelivery(organization, workProjectSeriesSchema));
                }
                case INTERSECTING_COURSES -> {
                    List<Integer> intersectingClasses = getList(allRowsAsStrings1.get(i).get(1)).stream().map(Integer::parseInt).toList();
                    for (Integer intersectingClass : intersectingClasses) {
                        Organization organization = organizationMap.get(organizationNames.get(intersectingClass));
                        deliveries.add(new WorkProjectSeriesDelivery(organization, workProjectSeriesSchema));
                    }
                }
                }

        }

        deliveries.forEach(session::persist);

        session.flush();

    }

    @NotNull
    private static List<String> getList(String csvString) {
        return Arrays.stream(csvString.split(",")).map(String::trim).toList();
    }
}
