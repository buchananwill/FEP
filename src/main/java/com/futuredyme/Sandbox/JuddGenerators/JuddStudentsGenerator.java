package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Party.Graph.PartyNodeRepository;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationshipRepository;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Poi.Xssf.CourseSummaryXlsxWriter;
import com.futuredyme.Poi.Xssf.OptionsParser;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.GeneratorsV2.PersonGenerator;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.RandomElectiveSubjects;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.Scheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.ServiceLayers.Repositories.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Profile("init-judd")
public class JuddStudentsGenerator {

    private static final Logger logger = LoggerFactory.getLogger(JuddStudentsGenerator.class);
    private static final String optionsFilePath = System.getenv("OPTIONS_FILE_PATH");
    /** If it's Sep-Dec, add 7, otherwise add 6, to determine the graduation reference point. */
    public static final int FURTHEST_GRADUATION_YEAR = LocalDateTime.now().getMonth().getValue() > 8 ? LocalDateTime.now().getYear() + 7 : LocalDateTime.now().getYear() + 6;

    private final Map<Integer, KnowledgeLevel> yearGroupKnowledgeLevelMap = new HashMap<>();

    private final List<PartyNode> partyNodeList = new ArrayList<>();

    private final Map<Integer, Organization> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<UserRole>> yearGroupUserROleCohortMap = new HashMap<>();
    private final Map<Integer, List<Person>> yearGroupPersonCohortMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();

    private final List<UserRole> allStudents = new ArrayList<>();
    private final List<Person> allStudentPersons = new ArrayList<>();

    private final Map<Party, PartyNode> organizationPartyNodeMap = new HashMap<>();
    private final UserRoleTypeRepository userRoleTypeRepository;
    private final OrganizationTypeRepository organizationTypeRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final PersonGenerator personGenerator;
    private final OrganizationRepository organizationRepository;
    private final UserRoleRepository userRoleRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final ElectiveCarouselOptimisation electiveCarouselOptimisation;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private int currentYearGroupInit = 0;

    private OrganizationType yearGroupCohort;
    private final Map<UserRole, CarouselOrder> personElectiveRankingMap = new HashMap<>();
    private JuddCourseCacheFromDatabase juddCourses;

    private UserRoleType studentUserRoleType;
    private final PartyNodeRepository partyNodeRepository;
    private final CarouselGroupRepository carouselGroupRepository;
    private final CarouselOrderRepository carouselOrderRepository;
    private final PartyRoleRelationshipRepository partyRoleRelationshipRepository;
    private final ProviderRoleRepository providerRoleRepository;
    private final Map<Integer, CarouselGroup> integerCarouselGroupMap = new HashMap<>();


    public JuddStudentsGenerator(UserRoleTypeRepository userRoleTypeRepository, OrganizationTypeRepository organizationTypeRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, PersonGenerator personGenerator, OrganizationRepository organizationRepository, UserRoleRepository userRoleRepository,
                                 PartyNodeRepository partyNodeRepository, WorkSchemaNodeRepository workSchemaNodeRepository,
                                 CarouselGroupRepository carouselGroupRepository,
                                 CarouselOrderRepository carouselOrderRepository,
                                 PartyRoleRelationshipRepository partyRoleRelationshipRepository,
                                 ProviderRoleRepository providerRoleRepository, ElectiveCarouselOptimisation electiveCarouselOptimisation, WorkTaskTypeRepository workTaskTypeRepository) {
        this.userRoleTypeRepository = userRoleTypeRepository;
        this.organizationTypeRepository = organizationTypeRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.personGenerator = personGenerator;
        this.organizationRepository = organizationRepository;
        this.userRoleRepository = userRoleRepository;
        this.partyNodeRepository = partyNodeRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.carouselOrderRepository = carouselOrderRepository;
        this.partyRoleRelationshipRepository = partyRoleRelationshipRepository;
        this.providerRoleRepository = providerRoleRepository;
        this.electiveCarouselOptimisation = electiveCarouselOptimisation;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @Transactional
    public void run() {


            // Types of Organization already in the database.
        this.studentUserRoleType = userRoleTypeRepository.findByName(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);
        this.yearGroupCohort = organizationTypeRepository.findByName(PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME).orElseThrow();

            // All WorkProjectSchemas
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaRepository.findAll();
            juddCourses = new JuddCourseCacheFromDatabase(workProjectSeriesSchemaList);

            // Some number constants
            int numberOfPersonsPerYearLowerSchool = 180;
            int numberOfSixthFormPerYear = 200;


            // Caching the schemas by year group.
            for (int i = 7; i < 14; i++) {
                yearGroupKnowledgeLevelMap.put(i, juddCourses.getKnowledgeLevel(i));
            }

            for (int i = 7; i < 14; i++) {
                if (i == 12) {
                    getStudentsFromOptionsFile(i);
                    continue;
                }
                int studentCount = i <= 11 ? numberOfPersonsPerYearLowerSchool : numberOfSixthFormPerYear;
                int entryYear = FURTHEST_GRADUATION_YEAR - i;
                Organization studentYearGroupCohort = new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort);
                organizationRepository.save(studentYearGroupCohort);
                yearGroupCohortMap.put(i, studentYearGroupCohort);

                List<Person> studentPersons = new ArrayList<>();//Utils.generatePersons(studentCount, randomNameGenerator);
                for (int j = 0; j < studentCount; j++) {
                    studentPersons.add(personGenerator.get());
                }
                allStudentPersons.addAll(studentPersons);
                yearGroupPersonCohortMap.put(i, studentPersons);
            }

            for (int i = 7; i < 14; i++){
                this.currentYearGroupInit = i;
                if (i == 12)continue;
                List<Person> studentPersons = yearGroupPersonCohortMap.get(i);
                List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
                yearGroupUserROleCohortMap.put(i, userRoleList);
                allStudents.addAll(userRoleList);
                studentPersons.forEach(this::addStudentToCohort);
            };
            // Random Year Subject choices.
            RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);
        userRoleRepository.saveAll(allStudents);
        partyNodeRepository.saveAll(partyNodeList);
        partyNodeRepository.saveAll(organizationPartyNodeMap.values());

            // Returning this to 4 subjects for everyone but year 9. A-Level no longer 5 blocks.
            for (int i = 9; i < 14; i++) {
                if (i == 12) continue;
                int howMany = i < 11 ? 5 : 4;
                CarouselGroup carouselGroup = initializeCarouselGroup(i, howMany);
                List<UserRole> userRoleList = new ArrayList<>(this.getStudentsInCohort(i));
                Map<UserRole, List<WorkProjectSeriesSchema>> nextElectives = Utils.randomiseElectives(userRoleList, randomElectiveSubjects, this.yearGroupKnowledgeLevelMap.get(i), howMany, personElectiveRankingMap, carouselGroup);
            }

            ArrayList<CarouselOrder> carouselOrders = new ArrayList<>(personElectiveRankingMap.values());

        carouselGroupRepository.saveAll((integerCarouselGroupMap.values()));
        carouselOrderRepository.saveAll(carouselOrders);
        partyRoleRelationshipRepository.saveAll(this.relationshipList);


        for (int i = 9; i < 14; i++) {
            CarouselGroup carouselGroup = integerCarouselGroupMap.get(i);
            electiveCarouselOptimisation.initialiseAndPersistCarousels(yearGroupUserROleCohortMap.get(i), carouselGroup);

        }


        List<WorkTaskType> allWorkTaskTypes = yearGroupKnowledgeLevelMap.values()
                .stream()
                .map(KnowledgeLevel::getWorkTaskTypes)
                .flatMap(Collection::stream)
                .toList();
                Set<WorkTaskType> superfluousWtt = allWorkTaskTypes.stream()
                        .filter(wtt -> wtt.getWorkProjectSeriesSchemas().isEmpty())
                        .collect(Collectors.toSet());

        workTaskTypeRepository.deleteAll(superfluousWtt);

        try {
            XssfReadWrite xssfReadWrite = XssfReadWrite.openWorkBook(HierarchyTestGenerator.workbookPath);
            Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> collect = yearGroupKnowledgeLevelMap.values()
                    .stream()
                    .map(KnowledgeLevel::getWorkTaskTypes)
                    .flatMap(Collection::stream)
                    .map(WorkTaskType::getWorkProjectSeriesSchemas)
                    .flatMap(Collection::stream)
                    .collect(Collectors.groupingBy(WorkProjectSeriesSchema::getKnowledgeLevel));
            CourseSummaryXlsxWriter courseSummaryXlsxWriter = new CourseSummaryXlsxWriter(collect, xssfReadWrite);
            courseSummaryXlsxWriter.write();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private @NotNull CarouselGroup initializeCarouselGroup(int i, int howMany) {
        KnowledgeLevel knowledgeLevel = juddCourses.getKnowledgeLevel(i);
        Set<WorkProjectSeriesSchema> optionalCourses = juddCourses.getOptionalCourses(knowledgeLevel);
        String carouseGroupName = getCarouseGroupName(i);
        WorkSchemaNode workSchemaNode = new WorkSchemaNode(carouseGroupName);
        workSchemaNodeRepository.save(workSchemaNode);
        CarouselGroup carouselGroup = new CarouselGroup(workSchemaNode);
        carouselGroup.setKnowledgeLevel(knowledgeLevel);
        integerCarouselGroupMap.put(i, carouselGroup);
        carouselGroup.setName(carouseGroupName);
        for (int j = 0; j < howMany; j++) {
            WorkSchemaNode workSchemaNodeForCarousel = new WorkSchemaNode(String.format("%d.%d", i, j));
            workSchemaNodeRepository.save(workSchemaNodeForCarousel);
            carouselGroup.addCarousel(workSchemaNodeForCarousel);
        }
        optionalCourses
                .forEach(carouselGroup::addOption);
        return carouselGroup;
    }

    private static String getCarouseGroupName(int i) {
        return String.format("Year %s", i);
    }

    private void getStudentsFromOptionsFile(int i) {
        this.currentYearGroupInit = i;
        Optional<OptionsParser> optionsParserOptional = OptionsParser.getOptionsParser(optionsFilePath);
        if (optionsParserOptional.isEmpty())
            return;
        OptionsParser optionsParser = optionsParserOptional.get();
        optionsParser.shuffleEachSheet();
        int entryYear = getEntryYear(i);
        Organization organization = new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort);
        organizationRepository.save(organization);
        yearGroupCohortMap.put(i, organization);
        CarouselGroup carouselGroup = initializeCarouselGroup(i, 4);

        Set<String> allParsedShortCodes = new HashSet<>();

        List<Person> studentPersons = new ArrayList<>();
        List<List<String>> shortCodesList = new ArrayList<>();
        int personCounter = 0;
        while (optionsParser.hasNextCellWithWrapping() && personCounter < 200) {
            List<String> nameList = new ArrayList<>();
            for (int j = 0; j < 2; j++) {
                nameList.add(optionsParser.getNextCellWithWrapping());
            }
            List<String> shortCodeList = new ArrayList<>();
            for (int j = 0; j < 4; j++) {
                if (optionsParser.hasNextCell()) {
                    String nextCell = optionsParser.getNextCell();
                    if (nextCell.equalsIgnoreCase("No")) nextCell = "Ps";
                    String shortCode = nextCell;
                    shortCodeList.add(shortCode);
                    allParsedShortCodes.add(shortCode);
                }
            }
            if (!shortCodeList.isEmpty()) {
                shortCodesList.add(shortCodeList);
            }
            Person person = personGenerator.get();
            studentPersons.add(person);
            personCounter++;
        }

        studentPersons.forEach(this::addStudentToCohort);
        List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
        userRoleRepository.saveAll(userRoleList);
        yearGroupUserROleCohortMap.put(i, userRoleList);

        Map<String, WorkProjectSeriesSchema> shortCodeToSchemaMap = juddCourses.getAllCourses()
                .stream()
                .filter(schema -> schema.getWorkTaskType().getKnowledgeLevel().getLevelOrdinal() == i)
                .filter(s -> s.getShortCode() != null).collect(Collectors.toMap(
                WorkProjectSeriesSchema::getShortCode,
                Function.identity()
        ));

        Utils.parseElectives(userRoleList, shortCodesList, personElectiveRankingMap, shortCodeToSchemaMap, carouselGroup);

    }

    private static int getEntryYear(int i) {
        return FURTHEST_GRADUATION_YEAR - i;
    }

    private void addStudentToCohort(Person person) {
        PartyNode partyNode = new PartyNode(person);
        Organization organization = this.yearGroupCohortMap.get(this.currentYearGroupInit);
        PartyNode partyNodeParent = organizationPartyNodeMap.computeIfAbsent(organization, k -> new PartyNode(organization));
        partyNode.attachToParent(partyNodeParent);
        partyNodeList.add(partyNode);
    }

    private UserRole registerStudent(Person person) {
        KnowledgeLevel knowledgeLevel = this.yearGroupKnowledgeLevelMap.get(this.currentYearGroupInit);

        UserRole userRole = new UserRole(knowledgeLevel.getKnowledgeLevelSeries(), person);
        userRole.setName(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);
        userRole.setUserRoleType(studentUserRoleType);
        return userRole;

    }
//
//    private void generateFormGroups(List<UserRole> userRoleList) {
//        int formGroupSizeCounter = 0;
//        ProviderRole currentFormGroup = null;
//        List<ProviderRole> formGroupRoleList = new ArrayList<>();
//        List<PartyRoleRelationship> relationshipList = this.relationshipList;
//        for (UserRole userRole : userRoleList) {
//            if (currentFormGroup == null || formGroupSizeCounter >= 30) {
//                currentFormGroup = getNextFormGroup();
//                formGroupRoleList.add(currentFormGroup);
//                formGroupSizeCounter = 0;
//            }
//            KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
//            WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
//            if (workTaskType == null) {
//                System.out.println("Halt, who goes there!");
//                continue;
//            }
//            PartyRoleRelationship partyRoleRelationship = new PartyRoleRelationship(workTaskType, currentFormGroup, userRole);
//            relationshipList.add(partyRoleRelationship);
//            formGroupSizeCounter++;
//        }
//        formGroupMap.put(currentYearGroupInit, formGroupRoleList);
//
//    }

    private List<UserRole> getStudentsInCohort(int cohortInt) {
        Set<Party> personsInCohort = new HashSet<>(getPersonsInCohort(cohortInt));
        return allStudents.stream().filter(userRole -> personsInCohort.contains(userRole.getParty())).toList();
    }
//
//    private ProviderRole getNextFormGroup() {
//        KnowledgeLevel knowledgeLevel = yearGroupServiceCategoryMap.get(currentYearGroupInit);
//        WorkTaskType workTaskType = knowledgeLevelServiceProductTypeHashMap.get(knowledgeLevel);
//        Organization nextFormGroup = new Organization(String.format("Form Group %s", formGroupCounter.getAndIncrement())).setOrganizationType(studentGroupType);
//        partyNodeMap.put(nextFormGroup, new PartyNode(nextFormGroup));
//        return new ProviderRole(workTaskType.getKnowledgeDomain(), nextFormGroup);
//    }

    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        Organization organization = yearGroupCohortMap.get(cohortYearGroupInt);
        return organizationPartyNodeMap.get(organization).getClosuresAsParent().stream().map(Closure::getChild).map(PartyNode::getParty).map(JuddStudentsGenerator.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }

    @NotNull
    private static Function<Party, Person> convertPartyToPersonOrNull() {
        return party -> {
            if (party instanceof Person person) return person;
            else return null;
        };
    }

}
