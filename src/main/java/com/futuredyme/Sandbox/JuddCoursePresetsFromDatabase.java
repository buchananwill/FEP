package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Spring.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.Spring.AcademicScheduling.Services.StudentService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;


import static com.futuredyme.Sandbox.CoreTypes.*;

public class JuddCoursePresetsFromDatabase implements CoursePresets {

    private Map<ServiceProductCategory, Integer> teachersPerSubjectMap = new HashMap<>();
    private ServiceProductType secondarySchoolTeaching;
    private ServiceProductCategory carousel;
    private ServiceProductCategory teaching;
    private ServiceProductType carouselProductType;
    private ServiceProductCategoryType academicYear;
    private ServiceProductType lesson;


    private final Map<ServiceProductCategory, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;

    public JuddCoursePresetsFromDatabase(Session openSession) {
        List<ServiceProductCycleSchema> serviceProductCycleSchemaList = openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
        this.carousel = AcademicDataService.getServiceProductCategory(openSession, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME);
        this.lesson = AcademicDataService.getServiceProductType(openSession, CoreTypes.LESSON_SERVICE_PRODUCT_TYPE_NAME);
        this.academicYear = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.ACADEMIC_YEAR_NAME, ServiceProductCategoryType.class);
        this.teaching = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.TEACHING_NAME, ServiceProductCategory.class);
        this.carouselProductType = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, ServiceProductType.class);
        this.secondarySchoolTeaching = AcademicDataService.getUniquelyNamedEntityByName(openSession, CoreTypes.SECONDARY_SCHOOL_SERVICE_PRODUCT_TYPE_NAME, ServiceProductType.class);


        yearSubjectCourseMap = getAcademicLevelMapMap(serviceProductCycleSchemaList);


    }

    @Override
    public ServiceProductCycleSchema getCourse(ServiceProductCategory yearGroupProductCategory, String subjectName) {
        return yearSubjectCourseMap.get(yearGroupProductCategory).get(subjectName);
    }

    private Map<ServiceProductCategory, Map<String, ServiceProductCycleSchema>> getAcademicLevelMapMap(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {
        Map<ServiceProductCategory, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
        Map<ServiceProductCategory, List<ServiceProductCycleSchema>> intermediaryMap = serviceProductCycleSchemaList.stream().collect(Collectors.groupingBy(ServiceProductCycleSchema::getServiceProductCategory));
        yearSubjectCourseMap = intermediaryMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        serviceProductGroupListEntry -> serviceProductGroupListEntry.getValue().stream()
                                .collect(Collectors.toMap(
                                        course -> {
                                            String subjectName = course.getServiceProductType().getProductCategory().getName();
                                            if (!subjectName.equals(SubjectName.MATHS.toString())) return subjectName;
                                            else if (course.getName().contains(SubjectName.FURTHER_MATHS_1.toString()))
                                                return FURTHER_MATHS_1;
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
    public Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductCategory yearGroupProductCategory) {
        int yearGroupInt = getLevel(yearGroupProductCategory);

        return switch (yearGroupInt) {
            case 7, 8 -> obligatoryLowerSchoolCourses(yearGroupProductCategory);
            case 9, 10, 11 -> obligatoryGCSECourses(yearGroupProductCategory);
            case 12 -> obligatoryYear12Courses(yearGroupProductCategory);
            case 13 -> obligatoryYear13Courses(yearGroupProductCategory);
            default -> throw new IllegalArgumentException("No courses for year group " + yearGroupProductCategory.getName());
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

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(ServiceProductCategory serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses(ServiceProductCategory serviceProductGroup) {
        ServiceProductCycleSchema serviceProductCycleSchema = yearSubjectCourseMap.get(serviceProductGroup).get(SubjectName.FORM_PERIOD.toString());
        if (serviceProductCycleSchema == null) return new HashSet<>();
        return Set.of(serviceProductCycleSchema);
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses(ServiceProductCategory serviceProductGroup) {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(ServiceProductCategory serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>();
        List<SubjectName> subjectNames = List.of(SubjectName.ENGLISH, SubjectName.MATHS, SubjectName.PE, SubjectName.RS, SubjectName.BIOLOGY, SubjectName.CHEMISTRY, SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(serviceProductGroup).get(subjectName.toString())));
        obligatoryCourses.removeIf(Objects::isNull);
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
    }


    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductCategory yearGroupProductCategory) {

        HashSet<ServiceProductCycleSchema> optionalCours = new HashSet<>(yearSubjectCourseMap.get(yearGroupProductCategory).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(yearGroupProductCategory);
        if (obligatoryCours != null) optionalCours.removeAll(obligatoryCours);
        Set<String> neverOptional = Set.of(SubjectName.GAMES.toString(), SubjectName.REGISTRATION.toString(), SubjectName.LEARNING_DEVELOPMENT.toString(), SubjectName.FORM_PERIOD.toString());
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getProductCategory().getName()));
        return optionalCours;
    }


    @Override
    public int getIndependentTutorGroupSize(ServiceProductCategory yearGroupProductCategory) {
        return 30;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(ServiceProductCategory serviceProductGroup) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(ServiceProductCategory yearGroupProductCategory) {


        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return yearGroupProductCategory.getName().contains(String.valueOf(9)) ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(ServiceProductCategory serviceProductGroup) {
        throw new IllegalArgumentException("Operation not yet supported.");
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwidthLimit(ServiceProductCategory subject) {
        if (subject.getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) return 30;
        SubjectName subjectName = SubjectName.valueOf(subject.getName());
        switch (subjectName) {
//            case LATIN, CLASSICAL_CIV, MUSIC -> {
//                return 3;
//            }
//            case ART, COMPUTING, ECONOMICS, GP, PHILOSOPHY, FRENCH, GERMAN -> {
//                return 3;
//            }
//            case DESIGN_AND_T, RS -> {
//                return 4;
//            }
            case GEOGRAPHY, HISTORY, BIOLOGY, CHEMISTRY, PHYSICS -> {
                return 5;
            }
//            case ENGLISH -> {
//                return 7;
//            }
            case MATHS -> {
                return 13;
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
    public ServiceProductCategory getServiceProductCategory(int academicLevelValue) {
        return yearSubjectCourseMap.keySet().stream().filter(serviceProductGroup -> serviceProductGroup.getName().contains(String.valueOf(academicLevelValue))).findFirst().orElse(null);
    }

    @Override
    public Set<ServiceProductCycleSchema> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    @Override
    public ServiceProductType getSecondarySchoolTeaching() {
        return this.secondarySchoolTeaching;
    }
}
