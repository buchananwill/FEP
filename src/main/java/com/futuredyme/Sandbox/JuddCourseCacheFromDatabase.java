package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.StudentService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;


import static com.futuredyme.Sandbox.CoreTypes.InitializeTypes.*;

public class JuddCourseCacheFromDatabase implements CourseCache {

    private final Map<ServiceProductCategory, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
    private Map<ServiceProductCategory, Integer> teachersPerSubjectMap = new HashMap<>();

    public JuddCourseCacheFromDatabase(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {




        yearSubjectCourseMap = getAcademicLevelMapMap(serviceProductCycleSchemaList);


    }

    private Map<ServiceProductCategory, Map<String, ServiceProductCycleSchema>> getAcademicLevelMapMap(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {
        Map<ServiceProductCategory, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
        Map<ServiceProductCategory, List<ServiceProductCycleSchema>> intermediaryMap = serviceProductCycleSchemaList.stream().collect(Collectors.groupingBy(ServiceProductCycleSchema::getYearGroupProductCategory));
        yearSubjectCourseMap = intermediaryMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        JuddCourseCacheFromDatabase::extractCourseNames));
        return yearSubjectCourseMap;
    }

    private static Map<String, ServiceProductCycleSchema> extractCourseNames(Map.Entry<ServiceProductCategory, List<ServiceProductCycleSchema>> serviceProductGroupListEntry) {
        return serviceProductGroupListEntry.getValue().stream()
                .collect(Collectors.toMap(
                        JuddCourseCacheFromDatabase::extractCourseName,
                        course -> course));
    }

    private static String extractCourseName(ServiceProductCycleSchema course) {
        String subjectName = course.getServiceProductType().getProductCategory().getName();
        if (!subjectName.equalsIgnoreCase(AcademicTypes.MATHS)) return subjectName;
        else if (course.getName().contains(AcademicTypes.FURTHER_MATHS_1))
            return AcademicTypes.FURTHER_MATHS_1;
        else if (course.getName().contains(AcademicTypes.FURTHER_MATHS_2))
            return AcademicTypes.FURTHER_MATHS_2;
        else return AcademicTypes.MATHS;
    }

    public static int getYearGroupInt(ServiceProductCategory yearGroupProductCategory) {
        for (int i = 7; i < 14; i++) {
            if (yearGroupProductCategory.getName().contains(String.valueOf(i))) return i;
        }
        return -1;
    }

    public static int getYearGroupInt(PartyGroup partyGroup) {
        for (int i = 7; i < 14; i++) {
            int convertedYearGroupIntToEntryYear = StudentService.convertYearGroupIntToEntryYear(i);
            boolean contains = partyGroup.getName().contains(String.valueOf(convertedYearGroupIntToEntryYear));
            if (contains) return i;
            if (partyGroup.getName().contains(String.valueOf(i)) && !partyGroup.getPartyGroupType().getName().equals(PartyTypes.YEAR_GROUP_COHORT_TYPE_NAME)) return i;
        }
        return -1;
    }

    @Override
    public ServiceProductCycleSchema getCourse(ServiceProductCategory yearGroupProductCategory, String subjectName) {
        return yearSubjectCourseMap.get(yearGroupProductCategory).get(subjectName);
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

    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductCategory yearGroupProductCategory) {

        HashSet<ServiceProductCycleSchema> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(yearGroupProductCategory).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(yearGroupProductCategory);
        if (obligatoryCours != null) optionalCourses.removeAll(obligatoryCours);
        Set<String> neverOptional = Set.of(SubjectName.GAMES.toString(), SubjectName.REGISTRATION.toString(), SubjectName.LEARNING_DEVELOPMENT.toString(), SubjectName.FORM_PERIOD.toString());
        optionalCourses.removeIf(course -> neverOptional.contains(course.getServiceProductType().getProductCategory().getName()));
        return optionalCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(ServiceProductCategory serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getProductCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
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

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses(ServiceProductCategory serviceProductGroup) {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses(ServiceProductCategory serviceProductGroup) {
        ServiceProductCycleSchema serviceProductCycleSchema = yearSubjectCourseMap.get(serviceProductGroup).get(SubjectName.FORM_PERIOD.toString());
        if (serviceProductCycleSchema == null) return new HashSet<>();
        return Set.of(serviceProductCycleSchema);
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
        if (subject.getName().equals(AcademicTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) return 30;
        String subjectName = subject.getName();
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
            case AcademicTypes.GEOGRAPHY, AcademicTypes.HISTORY, AcademicTypes.BIOLOGY, AcademicTypes.CHEMISTRY, AcademicTypes.PHYSICS -> {
                return 5;
            }
//            case ENGLISH -> {
//                return 7;
//            }
            case AcademicTypes.MATHS -> {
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
    public ServiceProductCategory getYearGroupProductCategory(int academicLevelValue) {
        return yearSubjectCourseMap.keySet().stream().filter(serviceProductGroup -> serviceProductGroup.getName().contains(String.valueOf(academicLevelValue))).findFirst().orElse(null);
    }

    @Override
    public Set<ServiceProductCycleSchema> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }

}
