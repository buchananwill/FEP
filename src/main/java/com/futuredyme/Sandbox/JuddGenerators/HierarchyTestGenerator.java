package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Repositories.*;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Profile("init-judd")
public class HierarchyTestGenerator implements Runnable {
    private static final Map<WorkProjectSeriesSchema, AtomicInteger> schemaToNodeCounterMap = new HashMap<>();

    public static String workbookPath = System.getenv("HIERARCHY_XLSX");

    private final Logger logger = LoggerFactory.getLogger(HierarchyTestGenerator.class);
    private final OrganizationTypeRepository organizationTypeRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private XssfReadWrite workbookReader;
    private final OrganizationRepository organizationRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository;


    public HierarchyTestGenerator(OrganizationTypeRepository organizationTypeRepository,
                                  OrganizationRepository organizationRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository,
                                  WorkSchemaNodeRepository workSchemaNodeRepository,
                                  WorkSchemaNodeAssignmentRepository workSchemaNodeAssignmentRepository) {
        this.organizationTypeRepository = organizationTypeRepository;
        this.organizationRepository = organizationRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workSchemaNodeAssignmentRepository = workSchemaNodeAssignmentRepository;
    }

    @Override
    @Transactional
    public void run() {
        try {
            workbookReader = XssfReadWrite.openWorkBook(workbookPath);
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
                organizationMap.put(s, new Organization(s, yearBlock));
                organizationNames.add(s);
            }
            organizationRepository.saveAll(organizationMap.values());

            for (int i = 1; i < size ; i++) {

                String orgName = organizationNames.get(i-1);
                String membershipList = organizationSheet.get(i).get(1);

                if (membershipList == null || membershipList.isEmpty()) continue;
                List<String> parentOrgList = getList(membershipList).stream().map(s -> addYearPrefix(s, currentYear)).toList();

                Organization organization = organizationMap.get(orgName);

                for (String parentOrg : parentOrgList) {
                    Organization parent = organizationMap.get(parentOrg);
                    organization.attachToParent(parent);
                }






            }

//            organizationMap.values().stream().map(Organization::getAllClosures).flatMap(List::stream).forEach(session::persist);

            List<List<String>> allRowsAsStringsForSchemas = workbookReader.getAllRowsAsStrings(year*2+1);
            List<String> schemaNameList = allRowsAsStringsForSchemas.stream().map(l -> l.get(0)).toList();

            Map<String, WorkProjectSeriesSchema> nameToSchemaMap = workProjectSeriesSchemaRepository.findByNameIn(schemaNameList)// Find.findWorkProjectSchemasByName(session, new HashSet<>(schemaNameList))
                    .stream().collect(Collectors.toMap(
                    WorkProjectSeriesSchema::getName,
                    workProjectSeriesSchema -> workProjectSeriesSchema
            ));

            Map<Integer, KnowledgeLevel> fromKnowledgeLevelKl = nameToSchemaMap.values()
                    .stream()
                    .map(WorkProjectSeriesSchema::getKnowledgeLevel)
                    .distinct()
                    .collect(Collectors.toMap(
                            KnowledgeLevel::getLevelOrdinal,
                            Function.identity()
                    ));


            Map<String, WorkSchemaNode> rootSchemaNodeMap = new HashMap<>();
            for (int i = 0; i < schemaNameList.size(); i++) {
                WorkProjectSeriesSchema workProjectSeriesSchema = nameToSchemaMap.get(schemaNameList.get(i));
                if (Optional.ofNullable(workProjectSeriesSchema)
                        .map(WorkProjectSeriesSchema::getWorkTaskType)
                        .map(WorkTaskType::getName)
                        .map(String::toLowerCase)
                        .filter(name -> name.contains("carousel"))
                        .isPresent() || workProjectSeriesSchema == null) {
                    continue;
                }
                List<String> schemaBundleAssignmentList = allRowsAsStringsForSchemas.get(i);
                String optionalBundleKey = null;
                if (schemaBundleAssignmentList.size() >= 2) {
                    for (int bundleAssignment = 1; bundleAssignment < schemaBundleAssignmentList.size() - 1; bundleAssignment++) {
                        optionalBundleKey = schemaBundleAssignmentList.get(bundleAssignment);
                        if (optionalBundleKey == null) continue;
                        String bundleKey = optionalBundleKey;
                        WorkSchemaNode workSchemaRootNode = rootSchemaNodeMap.computeIfAbsent(bundleKey, k -> {
                            WorkSchemaNode computedRootNode = workSchemaNodeRepository.save(new WorkSchemaNode(String.format("Year %s: Bundle %s", currentYear, bundleKey)));
                            Optional.ofNullable(fromKnowledgeLevelKl.get(currentYear)).ifPresent(computedRootNode::setKnowledgeLevel);
                            return computedRootNode;
                        });
                        addToBundle(workProjectSeriesSchema, workSchemaRootNode);
                    }
                }


            }





//            rootSchemaNodeMap.values()
//                    .stream()
//                    .map(WorkSchemaNode::getClosureManager)
//                    .map(cm -> cm.getChildren(1))
//                    .flatMap(Set::stream)
//                    .forEach(session::persist);

            for (CarouselGroup cg : fromKnowledgeLevelKl.get(currentYear)
                    .getCarouselGroups()) {
                WorkSchemaNode workSchemaNode = rootSchemaNodeMap.get("1");
                cg.getWorkSchemaNode().getClosureManager().attachToParent(workSchemaNode);
            }


            List<WorkSchemaNodeAssignment> bundleDeliveries = new ArrayList<>();

            for (int i = 0; i < organizationNames.size(); i++) {
                String s = organizationNames.get(i);
                Organization organization = organizationMap.get(s);
                String bundleStringKey = organizationSheet.get(i+1).get(2);
                if (bundleStringKey == null) continue;
                WorkSchemaNode workSchemaNode = rootSchemaNodeMap.get(bundleStringKey);
                if (workSchemaNode == null) {
                    System.out.printf("Unexpected null: Year: %s, bundleStringKey: %s, organization: %s%n", currentYear, bundleStringKey, s);
                } else {
                    bundleDeliveries.add(new WorkSchemaNodeAssignment(organization, workSchemaNode));
                }
            }

            workSchemaNodeAssignmentRepository.saveAll(bundleDeliveries);
            workSchemaNodeRepository.flush();
        }



    }

    private void addToBundle(WorkProjectSeriesSchema workProjectSeriesSchema, WorkSchemaNode workSchemaRootNode) {
        if (workProjectSeriesSchema == null) {
            throw new IllegalArgumentException("Schema is null");
        }
        if (workProjectSeriesSchema.getId() == null) {
            throw new IllegalArgumentException(("schema ID is null"));
        }
        Integer levelOrdinal = workProjectSeriesSchema.getWorkTaskType().getKnowledgeLevel().getLevelOrdinal();
        if (workProjectSeriesSchema.getWorkTaskType().getKnowledgeDomain().getName().equals(AcademicConstants.MATHS) && Set.of(8, 9, 10, 11).contains(levelOrdinal)) {
            createParallelSets(workProjectSeriesSchema, workSchemaRootNode, levelOrdinal, Map.of(8, 3, 9, 7, 10, 6, 11, 6));
        } else if (workProjectSeriesSchema.getWorkTaskType().getKnowledgeDomain().getName().equals(AcademicConstants.DESIGN_AND_T) && Set.of(7, 8).contains(levelOrdinal)) {
            createParallelSets(workProjectSeriesSchema, workSchemaRootNode, levelOrdinal, Map.of(8, 2, 7, 2));
        } else {
            WorkSchemaNode workSchemaNode = workSchemaNodeRepository.save(new WorkSchemaNode(workProjectSeriesSchema));
            workSchemaNode.getClosureManager().attachToParent(workSchemaRootNode);
        }
    }

    private void createParallelSets(WorkProjectSeriesSchema workProjectSeriesSchema, WorkSchemaNode workSchemaRootNode, Integer levelOrdinal, Map<Integer, Integer> depthMap) {
        AtomicInteger setCounter = schemaToNodeCounterMap.computeIfAbsent(workProjectSeriesSchema, k -> new AtomicInteger(1));
        int depth = depthMap.getOrDefault(levelOrdinal, 1);
        String subjectName = workProjectSeriesSchema.getWorkTaskType().getKnowledgeDomain().getName();
        WorkSchemaNode intermediateNode = workSchemaNodeRepository.save(new WorkSchemaNode(String.format("%s Sets Year %d:%d", subjectName, levelOrdinal, (setCounter.get() / depth) + 1)));
        intermediateNode.setPreferCarousel(true);
        intermediateNode.setAllowBundle(false);
        for (int setNum = 0; setNum < depth; setNum++) {
            WorkSchemaNode workSchemaNode = workSchemaNodeRepository.save(new WorkSchemaNode(workProjectSeriesSchema));
            workSchemaNode.setName(String.format("Year %s %s Set %s", levelOrdinal, subjectName, setCounter.getAndIncrement()));
            workSchemaNode.getClosureManager().attachToParent(intermediateNode);
        }
        intermediateNode.getClosureManager().attachToParent(workSchemaRootNode);
    }

    @NotNull
    private static List<String> getList(String csvString) {
        return Arrays.stream(csvString.split(",")).map(String::trim).toList();
    }

    private static String addYearPrefix(String cellName, int year) {
        return String.format("%s: %s", year, cellName);
    }
}
