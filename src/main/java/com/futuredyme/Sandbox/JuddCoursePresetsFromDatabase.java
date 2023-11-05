package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.REST.AcademicScheduling.Services.StudentService;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME;

public class JuddCoursePresetsFromDatabase implements CoursePresets {

    private Map<ServiceProductCategory, Integer> teachersPerSubjectMap = new HashMap<>();
    private ServiceProductCategory secondarySchoolTeaching;
    private ServiceProductCategory carousel;
    private ServiceProductCategoryType teaching;
    private ServiceProductType carouselProductType;
    private ServiceProductGroupType academicLevel;
    private ServiceProductType lesson;


    private final Map<ServiceProductGroup, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;

    public JuddCoursePresetsFromDatabase(Session openSession) {
        List<ServiceProductCycleSchema> serviceProductCycleSchemaList = openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
        this.carousel = AcademicDataService.getServiceProductCategory(openSession, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME);
        this.lesson = AcademicDataService.getServiceProductType(openSession, CoreTypes.LESSON_SERVICE_PRODUCT_TYPE_NAME);
        this.academicLevel = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.ACADEMIC_LEVEL_NAME, ServiceProductGroupType.class);
        this.teaching = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.TEACHING_NAME, ServiceProductCategoryType.class);
        this.carouselProductType = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, ServiceProductType.class);
        this.secondarySchoolTeaching = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.SECONDARY_SCHOOL_SERVICE_PRODUCT_CATEGORY_NAME, ServiceProductCategory.class);


        yearSubjectCourseMap = getAcademicLevelMapMap(serviceProductCycleSchemaList);


    }

    @Override
    public ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, String subjectName) {
        return yearSubjectCourseMap.get(serviceProductGroup).get(subjectName);
    }

    @NotNull
    private Map<ServiceProductGroup, Map<String, ServiceProductCycleSchema>> getAcademicLevelMapMap(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {
        Map<ServiceProductGroup, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
        Map<ServiceProductGroup, List<ServiceProductCycleSchema>> intermediaryMap = serviceProductCycleSchemaList.stream().collect(Collectors.groupingBy(ServiceProductCycleSchema::getServiceProductGroup));
        yearSubjectCourseMap = intermediaryMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        serviceProductGroupListEntry -> serviceProductGroupListEntry.getValue().stream()
                                .collect(Collectors.toMap(
                                        course -> {
                                            String subjectName = course.getServiceProductType().getProductCategory().getName();
                                            if (!subjectName.equals(SubjectName.MATHS.toString())) return subjectName;
                                            else if (course.getName().contains(SubjectName.FURTHER_MATHS_1.toString()))
                                                return SubjectName.FURTHER_MATHS_1.toString();
                                            else if (course.getName().contains(SubjectName.FURTHER_MATHS_2.toString()))
                                                return SubjectName.FURTHER_MATHS_2.toString();
                                            else return SubjectName.MATHS.toString();
                                        },
                                        course -> course))));
        return yearSubjectCourseMap;
    }

    public JuddCoursePresetsFromDatabase(Session openSession, String subject) {
        List<ServiceProductCycleSchema> serviceProductCycleSchemaList = openSession.createSelectionQuery("from ServiceProductCycleSchema spcs " +
                        "where spcs.serviceProductType.productCategory = :subjectName", ServiceProductCycleSchema.class)
                .setParameter("name", subject.toUpperCase())
                .getResultList();

        yearSubjectCourseMap = getAcademicLevelMapMap(serviceProductCycleSchemaList);

    }

    @Override
    public ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, SubjectName subjectName) {
        return yearSubjectCourseMap.get(serviceProductGroup).get(subjectName.toString());
    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductGroup serviceProductGroup) {
        int yearGroupInt = getYearGroupInt(serviceProductGroup);

        return switch (yearGroupInt) {
            case 7, 8 -> obligatoryLowerSchoolCourses(serviceProductGroup);
            case 9, 10, 11 -> obligatoryGCSECourses(serviceProductGroup);
            case 12 -> obligatoryYear12Courses(serviceProductGroup);
            case 13 -> obligatoryYear13Courses(serviceProductGroup);
            default -> throw new IllegalArgumentException("No courses for year group " + serviceProductGroup.getName());
        };
    }

    @Override
    public int getTeachersPerSubject(ServiceProductCategory subject) {
        return this.teachersPerSubjectMap.get(subject);
    }

    public static int getYearGroupInt(ServiceProductGroup serviceProductGroup) {
        for (int i = 7; i < 14; i++) {
            if (serviceProductGroup.getName().contains(String.valueOf(i))) return i;
        }
        return -1;
    }

    public static int getYearGroupInt(PartyGroup partyGroup) {
        for (int i = 7; i < 14; i++) {
            int convertedYearGroupIntToEntryYear = StudentService.convertYearGroupIntToEntryYear(i);
            boolean contains = partyGroup.getName().contains(String.valueOf(convertedYearGroupIntToEntryYear));
            if (contains) return i;
            if (partyGroup.getName().contains(String.valueOf(i)) && !partyGroup.getPartyGroupType().getName().equals(CoreTypes.YEAR_GROUP_COHORT_TYPE_NAME)) return i;
        }
        return -1;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(ServiceProductGroup serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses(ServiceProductGroup serviceProductGroup) {
        ServiceProductCycleSchema serviceProductCycleSchema = yearSubjectCourseMap.get(serviceProductGroup).get(SubjectName.FORM_PERIOD.toString());
        if (serviceProductCycleSchema == null) return new HashSet<>();
        return Set.of(serviceProductCycleSchema);
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses(ServiceProductGroup serviceProductGroup) {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(ServiceProductGroup serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>();
        List<SubjectName> subjectNames = List.of(SubjectName.ENGLISH, SubjectName.MATHS, SubjectName.PE, SubjectName.RS, SubjectName.BIOLOGY, SubjectName.CHEMISTRY, SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(serviceProductGroup).get(subjectName.toString())));
        obligatoryCourses.removeIf(Objects::isNull);
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
    }


    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductGroup serviceProductGroup) {

        HashSet<ServiceProductCycleSchema> optionalCours = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(serviceProductGroup);
        if (obligatoryCours != null) optionalCours.removeAll(obligatoryCours);
        Set<String> neverOptional = Set.of(SubjectName.GAMES.toString(), SubjectName.REGISTRATION.toString(), SubjectName.LEARNING_DEVELOPMENT.toString(), SubjectName.FORM_PERIOD.toString());
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getProductCategory().getName()));
        return optionalCours;
    }


    @Override
    public int getIndependentTutorGroupSize(ServiceProductGroup serviceProductGroup) {
        return 30;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(ServiceProductGroup serviceProductGroup) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(ServiceProductGroup serviceProductGroup) {


        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return serviceProductGroup.getName().contains(String.valueOf(9)) ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(ServiceProductGroup serviceProductGroup) {
        throw new IllegalArgumentException("Operation not yet supported.");
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwdithLimit(ServiceProductCategory subject) {
        if (subject.getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) return 30;
        SubjectName subjectName = SubjectName.valueOf(subject.getName());
        switch (subjectName) {
//            case LATIN, CLASSICAL_CIV, MUSIC -> {
//                return 2;
//            }
//            case ART, COMPUTING, ECONOMICS, GP, PHILOSOPHY, FRENCH, GERMAN -> {
//                return 3;
//            }
//            case DESIGN_AND_T, RS -> {
//                return 4;
//            }
//            case GEOGRAPHY, HISTORY, BIOLOGY, CHEMISTRY, PHYSICS -> {
//                return 5;
//            }
//            case ENGLISH -> {
//                return 7;
//            }
            case MATHS -> {
                return 15;
            }
            default -> {
                return 10;
            }
        }
    }

    @Override
    public Set<ServiceProductCategory> getAllSubjects() {
        return yearSubjectCourseMap.values()
                .stream()
                .flatMap(stringCourseMap -> stringCourseMap.values().stream())
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getProductCategory)
                .collect(Collectors.toSet());
    }

    @Override
    public ServiceProductGroup getServiceProductGroup(int academicLevelValue) {
        return yearSubjectCourseMap.keySet().stream().filter(serviceProductGroup -> serviceProductGroup.getName().contains(String.valueOf(academicLevelValue))).findFirst().orElseGet(() -> {
            ServiceProductGroup serviceProductGroup = new ServiceProductGroup("Year " + academicLevelValue);
            yearSubjectCourseMap.put(serviceProductGroup, new HashMap<>());
            return serviceProductGroup;
        });
    }

    @Override
    public Set<ServiceProductCycleSchema> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    @Override
    public ServiceProductCategory getSecondarySchoolTeaching() {
        return this.secondarySchoolTeaching;
    }
}
