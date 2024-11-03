package com.futuredyme.Sandbox.SchoolGenerators;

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
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Poi.Xssf.OptionsParser;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.GeneratorsV2.PersonGenerator;
import com.futuredyme.Sandbox.RandomElectiveSubjects;
import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Repositories.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SchoolStudentsGenerator {

    public static final int NUMBER_OF_PERSONS_PER_YEAR_LOWER_SCHOOL = 180;
    public static final int NUMBER_OF_SIXTH_FORM_PER_YEAR = 200;
    private static final Logger logger = LoggerFactory.getLogger(SchoolStudentsGenerator.class);
    private static final String optionsClassPath = System.getenv("OPTIONS_FILE_PATH");
    /** If it's Sep-Dec, add 7, otherwise add 6, to determine the graduation reference point. */
    public static final int FURTHEST_GRADUATION_YEAR = LocalDateTime.now().getMonth().getValue() > 8 ? LocalDateTime.now().getYear() + 7 : LocalDateTime.now().getYear() + 6;
    public static final int PERSON_COUNT_SIXTH_FORM_PER_YEAR = 200;

    private Map<Integer, KnowledgeLevel> yearGroupKnowledgeLevelMap = new HashMap<>();

    private final List<PartyNode> partyNodeList = new ArrayList<>();

    private final Map<Integer, Organization> yearGroupCohortMap = new HashMap<>();
    private final Map<Integer, List<UserRole>> yearGroupUserRoleCohortMap = new HashMap<>();
    private final List<PartyRoleRelationship> relationshipList = new ArrayList<>();

    private final List<UserRole> allStudents = new ArrayList<>();

    private final Map<Party, PartyNode> organizationPartyNodeMap = new HashMap<>();
    private final UserRoleTypeRepository userRoleTypeRepository;
    private final OrganizationTypeRepository organizationTypeRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final PersonGenerator personGenerator;
    private final OrganizationRepository organizationRepository;
    private final UserRoleRepository userRoleRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private int currentYearGroupInit = 0;

    private OrganizationType yearGroupCohort;
    private final Map<UserRole, CarouselOrder> personElectiveRankingMap = new HashMap<>();

    private UserRoleType studentUserRoleType;
    private final PartyNodeRepository partyNodeRepository;
    private final CarouselGroupRepository carouselGroupRepository;
    private final CarouselOrderRepository carouselOrderRepository;
    private final PartyRoleRelationshipRepository partyRoleRelationshipRepository;
    private Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> knowledgeLevelListMap;


    public SchoolStudentsGenerator(UserRoleTypeRepository userRoleTypeRepository, OrganizationTypeRepository organizationTypeRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, PersonGenerator personGenerator, OrganizationRepository organizationRepository, UserRoleRepository userRoleRepository,
                                   PartyNodeRepository partyNodeRepository,
                                   CarouselGroupRepository carouselGroupRepository,
                                   CarouselOrderRepository carouselOrderRepository,
                                   PartyRoleRelationshipRepository partyRoleRelationshipRepository,
                                   WorkTaskTypeRepository workTaskTypeRepository) {
        this.userRoleTypeRepository = userRoleTypeRepository;
        this.organizationTypeRepository = organizationTypeRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.personGenerator = personGenerator;
        this.organizationRepository = organizationRepository;
        this.userRoleRepository = userRoleRepository;
        this.partyNodeRepository = partyNodeRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.carouselOrderRepository = carouselOrderRepository;
        this.partyRoleRelationshipRepository = partyRoleRelationshipRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @Transactional
    public void run() {


        // Types of Organization already in the database.
        this.studentUserRoleType = userRoleTypeRepository.findByName(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);
        this.yearGroupCohort = organizationTypeRepository.findByName(PartyAndRoleTypes.YEAR_GROUP_COHORT_TYPE_NAME).orElseThrow();
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaRepository.findAll();
        knowledgeLevelListMap = workProjectSeriesSchemaList.stream().collect(Collectors.groupingBy(WorkProjectSeriesSchema::getKnowledgeLevel));
        yearGroupKnowledgeLevelMap = knowledgeLevelListMap.keySet().stream().collect(Collectors.toMap(KnowledgeLevel::getLevelOrdinal, Function.identity()));

        createYearGroupCohorts();

        for (int i = 7; i < 14; i++) {
            createStudents(i);
        }


        // Random Year Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects();
//        userRoleRepository.saveAll(allStudents);
        partyNodeRepository.saveAll(partyNodeList);
        partyNodeRepository.saveAll(organizationPartyNodeMap.values());
        partyRoleRelationshipRepository.saveAll(this.relationshipList);

        // Returning this to 4 subjects for everyone but year 9. A-Level no longer 5 blocks.
        for (int i = 9; i < 14; i++) {
            if (i == 12) continue;
            int howMany = i < 11 ? 5 : 4;
            CarouselGroup carouselGroup = carouselGroupRepository.findByName(getCarouseGroupName(i));

            List<UserRole> userRoleList = new ArrayList<>(yearGroupUserRoleCohortMap.get(i));
            Map<UserRole, List<WorkProjectSeriesSchema>> nextElectives = Utils.randomiseElectives(userRoleList, randomElectiveSubjects, this.yearGroupKnowledgeLevelMap.get(i), howMany, personElectiveRankingMap, carouselGroup);
        }

        ArrayList<CarouselOrder> carouselOrders = new ArrayList<>(personElectiveRankingMap.values());

        carouselOrderRepository.saveAllAndFlush(carouselOrders);

        List<WorkTaskType> allWorkTaskTypes = yearGroupKnowledgeLevelMap.values()
                .stream()
                .map(KnowledgeLevel::getWorkTaskTypes)
                .flatMap(Collection::stream)
                .toList();
                Set<WorkTaskType> superfluousWtt = allWorkTaskTypes.stream()
                        .filter(wtt -> wtt.getWorkProjectSeriesSchemas().isEmpty())
                        .collect(Collectors.toSet());

        workTaskTypeRepository.deleteAll(superfluousWtt);




    }

    private void createStudents(int i) {
        if (i == 12) {
            getStudentsFromOptionsFile(i);
            return;
        }
        int studentCount = i <= 11 ? NUMBER_OF_PERSONS_PER_YEAR_LOWER_SCHOOL : NUMBER_OF_SIXTH_FORM_PER_YEAR;

        KnowledgeLevelSeries knowledgeLevelSeries = yearGroupKnowledgeLevelMap.get(i).getKnowledgeLevelSeries();
        List<Person> studentPersons = personGenerator.generate(studentCount);

        List<UserRole> userRoleList = studentPersons.stream().map(person -> createUserRole(person, knowledgeLevelSeries)).toList();
        userRoleRepository.saveAllAndFlush(userRoleList);

        yearGroupUserRoleCohortMap.put(i, userRoleList);
        allStudents.addAll(userRoleList);
        addStudentsToCohort(studentPersons);

    }

    private void addStudentsToCohort(List<Person> studentPersons) {
        partyNodeRepository.saveAllAndFlush(studentPersons.stream().map(this::addStudentToCohort).toList());
    }

    private void createYearGroupCohorts() {
        for (int i = 7; i < 14; i++) {
            int entryYear = FURTHEST_GRADUATION_YEAR - i;
            Organization studentYearGroupCohort = new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort);
            yearGroupCohortMap.put(i, studentYearGroupCohort);
        }
        organizationRepository.saveAllAndFlush(yearGroupCohortMap.values());
        List<PartyNode> organizationPartyNodes = yearGroupCohortMap.values().stream().map(organization -> organizationPartyNodeMap.computeIfAbsent(organization, k -> new PartyNode(organization))).toList();
        partyNodeRepository.saveAllAndFlush(organizationPartyNodes);
    }

    private static String getCarouseGroupName(int i) {
        return String.format("Year %s", i);
    }

    private void getStudentsFromOptionsFile(int i) {
        this.currentYearGroupInit = i;
        Optional<OptionsParser> optionsParserOptional = new OptionsParser.OptionsParserFactory(optionsClassPath).get();
        if (optionsParserOptional.isEmpty())
            return;
        OptionsParser optionsParser = optionsParserOptional.get();
        optionsParser.shuffleEachSheet();
        int entryYear = getEntryYear(i);
        Organization organization = new Organization(PartyAndRoleTypes.ENTRY_YEAR_COHORT_GROUP_NAME_PREFIX + " " + entryYear, yearGroupCohort);
        organizationRepository.save(organization);
        yearGroupCohortMap.put(i, organization);
        CarouselGroup carouselGroup = carouselGroupRepository.findByName(getCarouseGroupName(i));

        Set<String> allParsedShortCodes = new HashSet<>();

        List<List<String>> shortCodesList = new ArrayList<>();
        int personCounter = 0;
        List<Person> studentPersons = personGenerator.generate(PERSON_COUNT_SIXTH_FORM_PER_YEAR);
        while (optionsParser.hasNextCellWithWrapping() && personCounter < studentPersons.size()) {
            List<String> nameList = new ArrayList<>();
            for (int j = 0; j < 2; j++) {
                nameList.add(optionsParser.getNextCellWithWrapping());
            }
            Person person = studentPersons.get(personCounter);
            person.setName(String.join(",", nameList));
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
        }

        studentPersons.forEach(this::addStudentToCohort);
        List<UserRole> userRoleList = studentPersons.stream().map(this::registerStudent).toList();
        userRoleRepository.saveAll(userRoleList);
        yearGroupUserRoleCohortMap.put(i, userRoleList);

        Map<String, WorkProjectSeriesSchema> shortCodeToSchemaMap = knowledgeLevelListMap.values()
                .stream()
                .flatMap(Collection::stream)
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

    private PartyNode addStudentToCohort(Person person) {
        PartyNode partyNode = new PartyNode(person);
        Organization organization = this.yearGroupCohortMap.get(this.currentYearGroupInit);
        PartyNode partyNodeParent = organizationPartyNodeMap.get(organization);
        partyNode.attachToParent(partyNodeParent);
        partyNodeList.add(partyNode);
        return partyNode;
    }

    private UserRole registerStudent(Person person) {
        KnowledgeLevel knowledgeLevel = this.yearGroupKnowledgeLevelMap.get(this.currentYearGroupInit);
        KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevel.getKnowledgeLevelSeries();

        return createUserRole(person, knowledgeLevelSeries);

    }

    private @NotNull UserRole createUserRole(Person person, KnowledgeLevelSeries knowledgeLevelSeries) {
        UserRole userRole = new UserRole(knowledgeLevelSeries, person);
        userRole.setName(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);
        userRole.setUserRoleType(studentUserRoleType);
        return userRole;
    }


    private List<UserRole> getStudentsInCohort(int cohortInt) {
        Set<Party> personsInCohort = new HashSet<>(getPersonsInCohort(cohortInt));
        return allStudents.stream().filter(userRole -> personsInCohort.contains(userRole.getParty())).toList();
    }


    private Set<Person> getPersonsInCohort(int cohortYearGroupInt) {
        Organization organization = yearGroupCohortMap.get(cohortYearGroupInt);
        return organizationPartyNodeMap.get(organization).getClosuresAsParent().stream().map(Closure::getChild).map(PartyNode::getParty).map(SchoolStudentsGenerator.convertPartyToPersonOrNull()).collect(Collectors.toSet());
    }

    @NotNull
    private static Function<Party, Person> convertPartyToPersonOrNull() {
        return party -> {
            if (party instanceof Person person) return person;
            else return null;
        };
    }

}
