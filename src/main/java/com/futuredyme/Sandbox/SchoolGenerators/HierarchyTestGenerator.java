package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Poi.Xssf.XssfRead;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class HierarchyTestGenerator implements Runnable {
    private final Map<WorkProjectSeriesSchema, AtomicInteger> schemaToNodeCounterMap = new HashMap<>();

    public static String workbookPath = System.getenv("HIERARCHY_XLSX");

    private final Logger logger = LoggerFactory.getLogger(HierarchyTestGenerator.class);
    private final OrganizationTypeRepository organizationTypeRepository;

    private XssfRead workbookReader;
    private final OrganizationRepository organizationRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository;


    public HierarchyTestGenerator(OrganizationTypeRepository organizationTypeRepository,
                                  OrganizationRepository organizationRepository,
                                  WorkSchemaNodeRepository workSchemaNodeRepository,
                                  WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository) {
        this.organizationTypeRepository = organizationTypeRepository;
        this.organizationRepository = organizationRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workSchemaNodeAssignmentRepository = workSchemaNodeAssignmentRepository;
    }

    @Override
    @Transactional
    public void run() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(workbookPath)){
            workbookReader = XssfRead.openWorkBook(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }



        for (int year = 0; year < 7; year++) {
            int currentYear = year + 7;
            String yearBlockTypeName = String.format("Year %s", year + 7);
            OrganizationType yearBlock = organizationTypeRepository.findByName(yearBlockTypeName).orElseThrow(); // Find.findUniquelyNamedEntityByName(session, yearBlockTypeName, OrganizationType.class);

            Map<String, Organization> organizationMap = new HashMap<>();
            List<List<String>> organizationSheet = workbookReader.getAllRowsAsStrings(year*2);
            int size = organizationSheet.size();

            List<String> organizationNames = new ArrayList<>();


            for (int i = 1; i < size; i++) {
                String s = addYearPrefix(organizationSheet.get(i).get(0), currentYear);
                // 1. Creation
                addNewOrganizationToMapAndNameToList(organizationMap, s, yearBlock, organizationNames);
            }

            // 2. Baseline persistence
            organizationRepository.saveAll(organizationMap.values());

            // 3. Loop to assign parents
            for (int i = 1; i < size ; i++) {

                String orgName = organizationNames.get(i-1);
                String parentList = organizationSheet.get(i).get(1);

                if (parentList == null || parentList.isEmpty()) continue;
                // 3.1. Add namespace to data to avoid clashes.
                List<String> parentOrgList = convertRawNamesToNamespacedVersions(parentList, currentYear);

                Organization organization = organizationMap.get(orgName);

                // 3.2. Actual looping through parent names to fetch and attach.
                for (String parentOrg : parentOrgList) {
                    Organization parent = organizationMap.get(parentOrg);
                    organization.attachToParent(parent);
                }
            }


            // Low-effort blanket retrieval
            Map<String, WorkSchemaNode> rootSchemaNodeMap = MappingFunctions.getNameToEntityMap(workSchemaNodeRepository.findAll());



            List<WorkSchemaNodeAssignment> bundleDeliveries = new ArrayList<>();

            // 4. Loop to assign work to organizations
            for (int i = 0; i < organizationNames.size(); i++) {
                String s = organizationNames.get(i);
                Organization organization = organizationMap.get(s);
                String bundleStringKey = organizationSheet.get(i+1).get(2);
                if (bundleStringKey == null) continue;
                // 4.1 composing the WorkSchemaNode name on the assumption of a shared syntax/format!! BAD!
                WorkSchemaNode workSchemaNode = rootSchemaNodeMap.get(String.format("Year %d: Bundle %s",currentYear, bundleStringKey));
                if (workSchemaNode == null) {
                    System.out.printf("Unexpected null: Year: %s, bundleStringKey: %s, organization: %s%n", currentYear, bundleStringKey, s);
                } else {
                    bundleDeliveries.add(new WorkSchemaNodeAssignment(organization, workSchemaNode.getId()));
                }
            }

            workSchemaNodeAssignmentRepository.saveAll(bundleDeliveries);
            workSchemaNodeRepository.flush();
        }

        schemaToNodeCounterMap.clear();

    }

    private static @NotNull List<String> convertRawNamesToNamespacedVersions(String parentList, int currentYear) {
        List<String> parentOrgList = getList(parentList).stream().map(s -> addYearPrefix(s, currentYear)).toList();
        return parentOrgList;
    }

    private static void addNewOrganizationToMapAndNameToList(Map<String, Organization> organizationMap, String s, OrganizationType yearBlock, List<String> organizationNames) {
        organizationMap.put(s, new Organization(s, yearBlock));
        organizationNames.add(s);
    }

    @NotNull
    private static List<String> getList(String csvString) {
        return Arrays.stream(csvString.split(",")).map(String::trim).toList();
    }

    private static String addYearPrefix(String cellName, int year) {
        return String.format("%s: %s", year, cellName);
    }
}
