package com.futuredyme.Sandbox;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Scheduling.Build.Jank.CourseCache;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;

public class JuddCourseCacheFromDatabase implements CourseCache {

    private final Map<KnowledgeLevel, Map<String, WorkProjectSeriesSchema>> yearSubjectCourseMap;

    private final Map<Integer, KnowledgeLevel> integerKnowledgeLevelMap = new HashMap<>();

    public JuddCourseCacheFromDatabase(List<WorkProjectSeriesSchema> workProjectSeriesSchemaList) {


        workProjectSeriesSchemaList.stream().map(WorkProjectSeriesSchema::getKnowledgeLevel).distinct().forEach(kl -> integerKnowledgeLevelMap.put(kl.getLevelOrdinal(), kl));

        yearSubjectCourseMap = getAcademicLevelMapMap(workProjectSeriesSchemaList);


    }

    private Map<KnowledgeLevel, Map<String, WorkProjectSeriesSchema>> getAcademicLevelMapMap(List<WorkProjectSeriesSchema> workProjectSeriesSchemaList) {
        Map<KnowledgeLevel, Map<String, WorkProjectSeriesSchema>> yearSubjectCourseMap;
        Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> intermediaryMap = workProjectSeriesSchemaList.stream().collect(Collectors.groupingBy(serviceProductSeriesSchema -> serviceProductSeriesSchema.getWorkTaskType().getKnowledgeLevel()));
        yearSubjectCourseMap = intermediaryMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        JuddCourseCacheFromDatabase::extractCourseNames));
        return yearSubjectCourseMap;
    }

    private static Map<String, WorkProjectSeriesSchema> extractCourseNames(Map.Entry<KnowledgeLevel, List<WorkProjectSeriesSchema>> serviceProductGroupListEntry) {
        return serviceProductGroupListEntry.getValue().stream()
                .collect(Collectors.toMap(
                        JuddCourseCacheFromDatabase::extractCourseName,
                        course -> course));
    }

    private static String extractCourseName(WorkProjectSeriesSchema course) {
        String subjectName = course.getWorkTaskType().getKnowledgeDomain().getName();
        if (!subjectName.equalsIgnoreCase(AcademicConstants.MATHS)) return subjectName;
        else if (course.getName().contains(AcademicConstants.FURTHER_MATHS_1))
            return AcademicConstants.FURTHER_MATHS_1;
        else if (course.getName().contains(AcademicConstants.FURTHER_MATHS_2))
            return AcademicConstants.FURTHER_MATHS_2;
        else return AcademicConstants.MATHS;
    }

    @Override
    public Set<WorkProjectSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel) {
        int yearGroupInt = knowledgeLevel.getLevelOrdinal();

        return switch (yearGroupInt) {
            case 7, 8 -> obligatoryLowerSchoolCourses(knowledgeLevel);
            case 9, 10, 11 -> obligatoryGCSECourses(knowledgeLevel);
            case 12, 13 -> new HashSet<>();
            default -> throw new IllegalArgumentException("No courses for year group " + knowledgeLevel.getName());
        };
    }

    @Override
    public Set<WorkProjectSeriesSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel) {

        HashSet<WorkProjectSeriesSchema> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(knowledgeLevel).values());
        Set<WorkProjectSeriesSchema> obligatoryCourses = getObligatoryCourses(knowledgeLevel);
        if (obligatoryCourses != null) optionalCourses.removeAll(obligatoryCourses);
        Set<String> neverOptional = Set.of(AcademicConstants.GAMES, AcademicConstants.REGISTRATION, AcademicConstants.FORM_PERIOD, PE, GENERAL);
        if (knowledgeLevel.getLevelOrdinal() < 12) {
            neverOptional = new HashSet<>(neverOptional);
            neverOptional.add(PRIVATE_STUDY);
        }
        final Set<String> neverOptionalFinal = neverOptional;
        optionalCourses.removeIf(course -> neverOptionalFinal.contains(course.getWorkTaskType().getKnowledgeDomain().getName()));
        return optionalCourses;
    }

    private Set<WorkProjectSeriesSchema> obligatoryLowerSchoolCourses(KnowledgeLevel serviceProductGroup) {
        Set<WorkProjectSeriesSchema> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(serviceProductGroup).values());
        obligatoryCourses.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().getName().equals(AcademicConstants.GAMES));
        obligatoryCourses.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().getName().equals(AcademicConstants.REGISTRATION));
        return obligatoryCourses;
    }

    private Set<WorkProjectSeriesSchema> obligatoryGCSECourses(KnowledgeLevel knowledgeLevel) {
        Set<WorkProjectSeriesSchema> obligatoryCourses = new HashSet<>();
        List<String> subjectNames;
        subjectNames = List.of(ENGLISH, AcademicConstants.MATHS, AcademicConstants.PE, AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS);
        if (knowledgeLevel.getLevelOrdinal() == 11) {
            WorkProjectSeriesSchema rsSchemaObligatoryForYear11 = yearSubjectCourseMap.get(knowledgeLevel).get(RS);
            obligatoryCourses.add(rsSchemaObligatoryForYear11);
        }
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(knowledgeLevel).get(subjectName)));
        obligatoryCourses.removeIf(Objects::isNull);
        obligatoryCourses.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().getName().equals(AcademicConstants.GAMES));
        obligatoryCourses.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().getName().equals(AcademicConstants.REGISTRATION));
        return obligatoryCourses;
    }


    @Override
    public KnowledgeLevel getKnowledgeLevel(int academicLevelValue) {
        return integerKnowledgeLevelMap.get(academicLevelValue);
    }

    @Override
    public Set<WorkProjectSeriesSchema> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }

}
