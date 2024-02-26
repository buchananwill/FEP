package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Domain.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchemaRepository;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

        for (int i = 1; i < size ; i++) {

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

        List<List<String>> allRowsAsStringsForSchemas = workbookReader.getAllRowsAsStrings(1);
        List<String> list = allRowsAsStringsForSchemas.stream().map(l -> l.get(0)).toList();

        Map<String, WorkProjectSeriesSchema> nameToSchemaMap = Find.findWorkProjectSchemasByName(session, new HashSet<>(list)).stream().collect(Collectors.toMap(
                WorkProjectSeriesSchema::getName,
                workProjectSeriesSchema -> workProjectSeriesSchema
        ));

        Map<String, WorkSeriesSchemaBundle> workSeriesSchemaBundleMap = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            WorkProjectSeriesSchema workProjectSeriesSchema = nameToSchemaMap.get(list.get(i));
            AllocationType allocationType = workProjectSeriesSchema.getAllocationType();
            switch (allocationType) {
                case INDEPENDENT -> {
                    WorkSeriesSchemaBundle workSeriesSchemaBundle = workSeriesSchemaBundleMap.computeIfAbsent("4", k -> new WorkSeriesSchemaBundle("Bundle Independent"));
                    addToBundle(workProjectSeriesSchema, workSeriesSchemaBundle);
                }
                case YEAR_GROUP -> {
                    WorkSeriesSchemaBundle workSeriesSchemaBundle = workSeriesSchemaBundleMap.computeIfAbsent("1", k -> new WorkSeriesSchemaBundle("Bundle All Classes"));
                    addToBundle(workProjectSeriesSchema, workSeriesSchemaBundle);
                }
                case INTERSECTING_COURSES -> {
                    String key = allRowsAsStringsForSchemas.get(i).get(1);
                    WorkSeriesSchemaBundle workSeriesSchemaBundle = workSeriesSchemaBundleMap.computeIfAbsent(key, k -> new WorkSeriesSchemaBundle(String.format("Bundle %s", key)));
                    addToBundle(workProjectSeriesSchema, workSeriesSchemaBundle);
                }
                }

        }

        List<WorkSeriesBundleDelivery> bundleDeliveries = new ArrayList<>();

        for (int i = 0; i < organizationNames.size(); i++) {
            String s = organizationNames.get(i);
            Organization organization = organizationMap.get(s);
            String bundleStringKey = allRowsAsStrings.get(i+1).get(2);
            WorkSeriesSchemaBundle workSeriesSchemaBundle = workSeriesSchemaBundleMap.get(bundleStringKey);
            bundleDeliveries.add(new WorkSeriesBundleDelivery(organization, workSeriesSchemaBundle));
        }

        bundleDeliveries.forEach(session::persist);

        session.flush();

    }

    private static void addToBundle(WorkProjectSeriesSchema workProjectSeriesSchema, WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        WorkSeriesBundleItem workSeriesBundleItem = new WorkSeriesBundleItem(workProjectSeriesSchema, workSeriesSchemaBundle);
        workSeriesSchemaBundle.getWorkSeriesBundleItems().add(workSeriesBundleItem);
    }

    @NotNull
    private static List<String> getList(String csvString) {
        return Arrays.stream(csvString.split(",")).map(String::trim).toList();
    }
}
