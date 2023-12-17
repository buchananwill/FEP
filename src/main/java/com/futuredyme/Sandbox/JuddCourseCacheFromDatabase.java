package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.JuddPartyConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;
import static com.futuredyme.Sandbox.CoreTypes.JuddPartyConstants.compileRoomsPerSubjectMap;
import static com.futuredyme.Sandbox.CoreTypes.JuddPartyConstants.compileTeachersPerSubjectMap;

public class JuddCourseCacheFromDatabase implements CourseCache {

    private final Map<KnowledgeLevel, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
    private Map<KnowledgeLevel, Set<ServiceProductType>> yearProductTypeMap;

    private Map<Integer, KnowledgeLevel> integerKnowledgeLevelMap = new HashMap<>();
    private Map<ServiceProductType, Set<ServiceProductCycleSchema>> yearSubjectProductTypeMap;

    private final Map<String, Integer> teachersPerSubjectMap = new HashMap<>();

    private final Map<String, Integer> roomsPerSubjectMap = new HashMap<>();

    public JuddCourseCacheFromDatabase(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {


        serviceProductCycleSchemaList.stream().map(ServiceProductCycleSchema::getKnowledgeLevel).distinct().forEach(kl -> integerKnowledgeLevelMap.put(kl.getLevelOrdinal(), kl));

        yearSubjectCourseMap = getAcademicLevelMapMap(serviceProductCycleSchemaList);


    }

    public JuddCourseCacheFromDatabase(Map<KnowledgeLevel, Set<ServiceProductType>> serviceProductTypesByYearGroupProductType, Map<ServiceProductType, Set<ServiceProductCycleSchema>> serviceProductSchemasByServiceProductType) {
        compileTeachersPerSubjectMap(teachersPerSubjectMap);
        compileRoomsPerSubjectMap(roomsPerSubjectMap);
        yearProductTypeMap = serviceProductTypesByYearGroupProductType;
        yearProductTypeMap.keySet().forEach(kl -> integerKnowledgeLevelMap.put(kl.getLevelOrdinal(), kl));
        yearSubjectProductTypeMap = serviceProductSchemasByServiceProductType;
        yearSubjectCourseMap = new HashMap<>();
        yearProductTypeMap.keySet().forEach(
                knowledge -> {
                    Map<String, ServiceProductCycleSchema> put = yearSubjectCourseMap.computeIfAbsent(knowledge, k -> new HashMap<>());
                    Set<ServiceProductType> serviceProductTypes = yearProductTypeMap.get(knowledge);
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
        );

    }

    private Map<KnowledgeLevel, Map<String, ServiceProductCycleSchema>> getAcademicLevelMapMap(List<ServiceProductCycleSchema> serviceProductCycleSchemaList) {
        Map<KnowledgeLevel, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap;
        Map<KnowledgeLevel, List<ServiceProductCycleSchema>> intermediaryMap = serviceProductCycleSchemaList.stream().collect(Collectors.groupingBy(serviceProductCycleSchema -> serviceProductCycleSchema.getServiceProductType().getKnowledgeLevel()));
        yearSubjectCourseMap = intermediaryMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        JuddCourseCacheFromDatabase::extractCourseNames));
        return yearSubjectCourseMap;
    }

    private static Map<String, ServiceProductCycleSchema> extractCourseNames(Map.Entry<KnowledgeLevel, List<ServiceProductCycleSchema>> serviceProductGroupListEntry) {
        return serviceProductGroupListEntry.getValue().stream()
                .collect(Collectors.toMap(
                        JuddCourseCacheFromDatabase::extractCourseName,
                        course -> course));
    }

    private static String extractCourseName(ServiceProductCycleSchema course) {
        if (course.getServiceProductType().getName().equals(AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE)) return AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE;
        String subjectName = course.getServiceProductType().getKnowledgeDomain().getName();
        if (!subjectName.equalsIgnoreCase(AcademicConstants.MATHS)) return subjectName;
        else if (course.getName().contains(AcademicConstants.FURTHER_MATHS_1))
            return AcademicConstants.FURTHER_MATHS_1;
        else if (course.getName().contains(AcademicConstants.FURTHER_MATHS_2))
            return AcademicConstants.FURTHER_MATHS_2;
        else return AcademicConstants.MATHS;
    }

    public static int getYearGroupInt(KnowledgeLevel knowledgeLevel) {
        for (int i = 7; i < 14; i++) {
            if (knowledgeLevel.getName().contains(String.valueOf(i))) return i;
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
    public ServiceProductCycleSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName) {
        return yearSubjectCourseMap.get(knowledgeLevel).get(subjectName);
    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel) {
        int yearGroupInt = knowledgeLevel.getLevelOrdinal();

        return switch (yearGroupInt) {
            case 7, 8 -> obligatoryLowerSchoolCourses(knowledgeLevel);
            case 9, 10, 11 -> obligatoryGCSECourses(knowledgeLevel);
            case 12 -> obligatoryYear12Courses(knowledgeLevel);
            case 13 -> obligatoryYear13Courses(knowledgeLevel);
            default -> throw new IllegalArgumentException("No courses for year group " + knowledgeLevel.getName());
        };
    }

    @Override
    public int getTeachersPerSubject(KnowledgeDomain subject) {
        Optional<Integer> i = Optional.ofNullable(this.teachersPerSubjectMap.get(subject.getName()));
        return i.orElse(0);
    }

    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel) {

        HashSet<ServiceProductCycleSchema> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(knowledgeLevel).values());
        Set<ServiceProductCycleSchema> obligatoryCourses = getObligatoryCourses(knowledgeLevel);
        if (obligatoryCourses != null) optionalCourses.removeAll(obligatoryCourses);
        Set<String> neverOptional = Set.of(AcademicConstants.GAMES, AcademicConstants.REGISTRATION, AcademicConstants.LEARNING_DEVELOPMENT, AcademicConstants.FORM_PERIOD);
        optionalCourses.removeIf(course -> neverOptional.contains(course.getServiceProductType().getKnowledgeDomain().getName()));
        return optionalCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(KnowledgeLevel serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().getName().equals(AcademicConstants.GAMES));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().getName().equals(AcademicConstants.REGISTRATION));
        return obligatoryCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(KnowledgeLevel serviceProductGroup) {
        Set<ServiceProductCycleSchema> obligatoryCourses = new HashSet<>();
        List<String> subjectNames;
        if (serviceProductGroup.getLevelOrdinal() == 9) subjectNames = List.of(AcademicConstants.MATHS, AcademicConstants.PE, AcademicConstants.RS, AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS);
        else subjectNames = List.of(ENGLISH, AcademicConstants.MATHS, AcademicConstants.PE, AcademicConstants.RS, AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(serviceProductGroup).get(subjectName)));
        obligatoryCourses.removeIf(Objects::isNull);
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().getName().equals(AcademicConstants.GAMES));
        obligatoryCourses.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().getName().equals(AcademicConstants.REGISTRATION));
        return obligatoryCourses;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses(KnowledgeLevel serviceProductGroup) {
        return new HashSet<>();
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses(KnowledgeLevel knowledgeLevel) {
//        ServiceProductCycleSchema serviceProductCycleSchema = yearSubjectCourseMap.get(knowledgeLevel).get(AcademicConstants.FORM_PERIOD);
//        if (serviceProductCycleSchema == null) return new HashSet<>();
        return new HashSet<>();
    }

    @Override
    public int getIndependentTutorGroupSize(KnowledgeLevel yearGroupProductCategory) {
        return 30;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(KnowledgeLevel knowledgeLevel) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(KnowledgeLevel yearGroupProductCategory) {


        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return yearGroupProductCategory.getLevelOrdinal() == 9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(KnowledgeLevel serviceProductGroup) {
        throw new IllegalArgumentException("Operation not yet supported.");
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwidthLimit(ServiceProductCycleSchema serviceProductCycleSchema) {
        if (serviceProductCycleSchema.getServiceProductType().getName().equals(AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE)) return 30;
        String subjectName = serviceProductCycleSchema.getKnowledgeDomain().getName();
        return Optional.ofNullable(roomsPerSubjectMap.get(subjectName)).orElse(10);

//        switch (subjectName) {
//            case LATIN, CLASSICAL_CIV, MUSIC, GP, PHILOSOPHY-> {
//                return 2;
//            }
//            case ART, FRENCH, GERMAN -> {
//                return 3;
//            }
//            case DESIGN_AND_T, RS, ECONOMICS   -> {
//                return 4;
//            }
//            case AcademicConstants.GEOGRAPHY, AcademicConstants.HISTORY, AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS, COMPUTING  -> {
//                return 5;
//            }
//            case ENGLISH -> {
//                return 6;
//            }
//            case AcademicConstants.MATHS -> {
//                return 15;
//            }
//            default -> {
//                return 10;
//            }
//        }
    }

    @Override
    public Set<KnowledgeDomain> getAllSubjects() {
        return yearSubjectCourseMap.values()
                .stream()
                .flatMap(stringCourseMap -> stringCourseMap.values().stream())
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getKnowledgeDomain)
                .collect(Collectors.toSet());
    }

    @Override
    public KnowledgeLevel getKnowledgeLevel(int academicLevelValue) {
        return integerKnowledgeLevelMap.get(academicLevelValue);
    }

    @Override
    public Set<ServiceProductCycleSchema> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }

}
