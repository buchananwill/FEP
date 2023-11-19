package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

import java.util.*;
import java.util.stream.Collectors;


import static com.futuredyme.Sandbox.CoreTypes.InitializeTypes.*;

public class JuddCourseCacheFromDatabase implements CourseCache {

    private final Map<ServiceCategory, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
    private Map<ServiceProductType, Set<ServiceProductType>> yearProductTypeMap;
    private Map<ServiceProductType, Set<ServiceProductCycleSchema>> yearSubjectProductTypeMap;

    private Map<ServiceCategory, Integer> teachersPerSubjectMap = new HashMap<>();

    public JuddCourseCacheFromDatabase(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {




        yearSubjectCourseMap = getAcademicLevelMapMap(serviceProductCycleSchemaList);


    }

    public JuddCourseCacheFromDatabase(Map<ServiceProductType, Set<ServiceProductType>> serviceProductTypesByYearGroupProductType, Map<ServiceProductType, Set<ServiceProductCycleSchema>> serviceProductSchemasByServiceProductType) {
        yearProductTypeMap = serviceProductTypesByYearGroupProductType;
        yearSubjectProductTypeMap = serviceProductSchemasByServiceProductType;
        yearSubjectCourseMap = new HashMap<>();
        yearProductTypeMap.keySet().forEach(
                serviceProductType -> {
                    Map<String, ServiceProductCycleSchema> put = yearSubjectCourseMap.computeIfAbsent(serviceProductType.getServiceCategory(), k -> new HashMap<>());
                    if (put != null) {
                        Set<ServiceProductType> serviceProductTypes = yearProductTypeMap.get(serviceProductType);
                        if (serviceProductTypes != null) {
                            serviceProductTypes.forEach(subjectProductType -> {
                                Set<ServiceProductCycleSchema> serviceProductCycleSchemas = yearSubjectProductTypeMap.get(subjectProductType);
                                if (serviceProductCycleSchemas != null && !serviceProductCycleSchemas.isEmpty()) {
                                    ServiceProductCycleSchema serviceProductCycleSchema = serviceProductCycleSchemas.stream().findFirst().get();
                                    put.put(extractCourseName(serviceProductCycleSchema), serviceProductCycleSchema);
                                }
                            });
                        }
                    }
                }
        );

    }

    private Map<ServiceCategory, Map<String, ServiceProductCycleSchema>> getAcademicLevelMapMap(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {
        Map<ServiceCategory, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
        Map<ServiceCategory, List<ServiceProductCycleSchema>> intermediaryMap = serviceProductCycleSchemaList.stream().collect(Collectors.groupingBy(ServiceProductCycleSchema::getYearGroupProductCategory));
        yearSubjectCourseMap = intermediaryMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        JuddCourseCacheFromDatabase::extractCourseNames));
        return yearSubjectCourseMap;
    }

    private static Map<String, ServiceProductCycleSchema> extractCourseNames(Map.Entry<ServiceCategory, List<ServiceProductCycleSchema>> serviceProductGroupListEntry) {
        return serviceProductGroupListEntry.getValue().stream()
                .collect(Collectors.toMap(
                        JuddCourseCacheFromDatabase::extractCourseName,
                        course -> course));
    }

    private static String extractCourseName(ServiceProductCycleSchema course) {
        String subjectName = course.getServiceProductType().getServiceCategory().getName();
        if (!subjectName.equalsIgnoreCase(AcademicTypes.MATHS)) return subjectName;
        else if (course.getName().contains(AcademicTypes.FURTHER_MATHS_1))
            return AcademicTypes.FURTHER_MATHS_1;
        else if (course.getName().contains(AcademicTypes.FURTHER_MATHS_2))
            return AcademicTypes.FURTHER_MATHS_2;
        else return AcademicTypes.MATHS;
    }

    public static int getYearGroupInt(ServiceCategory yearGroupProductCategory) {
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
    public ServiceProductCycleSchema getCourse(ServiceCategory yearGroupProductCategory, String subjectName) {
        return yearSubjectCourseMap.get(yearGroupProductCategory).get(subjectName);
    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceCategory yearGroupProductCategory) {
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
    public int getTeachersPerSubject(ServiceCategory subject) {
        return this.teachersPerSubjectMap.get(subject);
    }

    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceCategory yearGroupProductCategory) {

        HashSet<ServiceProductCycleSchema> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(yearGroupProductCategory).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(yearGroupProductCategory);
        if (obligatoryCours != null) optionalCourses.removeAll(obligatoryCours);
        Set<String> neverOptional = Set.of(SubjectName.GAMES.toString(), SubjectName.REGISTRATION.toString(), SubjectName.LEARNING_DEVELOPMENT.toString(), SubjectName.FORM_PERIOD.toString());
        optionalCourses.removeIf(course -> neverOptional.contains(course.getServiceProductType().getServiceCategory().getName()));
        return optionalCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(ServiceCategory serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getServiceCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getServiceCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(ServiceCategory serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>();
        List<SubjectName> subjectNames = List.of(SubjectName.ENGLISH, SubjectName.MATHS, SubjectName.PE, SubjectName.RS, SubjectName.BIOLOGY, SubjectName.CHEMISTRY, SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(serviceProductGroup).get(subjectName.toString())));
        obligatoryCourses.removeIf(Objects::isNull);
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getServiceCategory().getName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getServiceCategory().getName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses(ServiceCategory serviceProductGroup) {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses(ServiceCategory serviceProductGroup) {
        ServiceProductCycleSchema serviceProductCycleSchema = yearSubjectCourseMap.get(serviceProductGroup).get(SubjectName.FORM_PERIOD.toString());
        if (serviceProductCycleSchema == null) return new HashSet<>();
        return Set.of(serviceProductCycleSchema);
    }

    @Override
    public int getIndependentTutorGroupSize(ServiceCategory yearGroupProductCategory) {
        return 30;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(ServiceCategory serviceProductGroup) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(ServiceCategory yearGroupProductCategory) {


        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return yearGroupProductCategory.getName().contains(String.valueOf(9)) ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(ServiceCategory serviceProductGroup) {
        throw new IllegalArgumentException("Operation not yet supported.");
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwidthLimit(ServiceProductCycleSchema serviceProductCycleSchema) {
        if (serviceProductCycleSchema.getName().equals(AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE)) return 30;
        String subjectName = serviceProductCycleSchema.getName();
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
    public Set<ServiceCategory> getAllSubjects() {
        return yearSubjectCourseMap.values()
                .stream()
                .flatMap(stringCourseMap -> stringCourseMap.values().stream())
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getServiceCategory)
                .collect(Collectors.toSet());
    }

    @Override
    public ServiceCategory getYearGroupServiceCategory(int academicLevelValue) {
        return yearSubjectCourseMap.keySet().stream().filter(serviceProductGroup -> serviceProductGroup.getName().contains(String.valueOf(academicLevelValue))).findFirst().orElse(null);
    }

    @Override
    public Set<ServiceProductCycleSchema> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }

}
