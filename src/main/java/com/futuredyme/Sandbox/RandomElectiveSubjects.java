package com.futuredyme.Sandbox;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Scheduling.Build.Jank.CourseCache;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;

import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.MATHS;

public class RandomElectiveSubjects {
    private final CourseCache courseCache;


    private final Map<String, Integer> GCSEpools = new HashMap<>();

    private final static Map<String, Integer> GCSEpools1 = Map.of(
            AcademicConstants.RS, 200,
            AcademicConstants.GEOGRAPHY, 127,
            AcademicConstants.GERMAN, 99,
            AcademicConstants.HISTORY, 128,
            AcademicConstants.FRENCH, 72,
            AcademicConstants.COMPUTING, 70,
            AcademicConstants.DESIGN_AND_T, 53,
            AcademicConstants.MUSIC, 48,
            AcademicConstants.ART, 26,
            AcademicConstants.LATIN, 26
    );
    private final static Map<String, Integer> GCSEpools2 = Map.of(
            AcademicConstants.LEARNING_DEVELOPMENT, 75,
            AcademicConstants.DRAMA, 25,
            AcademicConstants.PE_AS_AN_OPTION, 50
    );

    private final static Map<String, Integer> ALevelPools1 = Map.of(
            AcademicConstants.CHEMISTRY, 134,
            AcademicConstants.PHYSICS, 128,
            AcademicConstants.BIOLOGY, 127,
            AcademicConstants.ECONOMICS, 101,
            MATHS, 250,
            AcademicConstants.FURTHER_MATHS_1, 60,
            AcademicConstants.FURTHER_MATHS_2, 60,
            AcademicConstants.COMPUTING, 46,
            AcademicConstants.GEOGRAPHY, 40,
            AcademicConstants.GP, 38
    );

    private final static Map<String, Integer> ALevelPools2 = Map.of(
            AcademicConstants.HISTORY, 35,
            AcademicConstants.PHILOSOPHY, 32,
            AcademicConstants.ENGLISH, 31,
            AcademicConstants.MUSIC, 20,
            AcademicConstants.CLASSICAL_CIV, 20,
            AcademicConstants.DESIGN_AND_T, 18,
            AcademicConstants.GERMAN, 16,
            AcademicConstants.FRENCH, 16,
            AcademicConstants.PE, 11,
            AcademicConstants.RS, 12
    );

    private final static Map<String, Integer> ALevelPools3 = Map.of(
            AcademicConstants.LATIN, 12,
            AcademicConstants.ART, 8
    );

    public RandomElectiveSubjects(CourseCache courseCache) {
        this.courseCache = courseCache;
        this.GCSEpools.putAll(GCSEpools1);
        this.GCSEpools.putAll(GCSEpools2);

    }

    public CarouselOrder getControlledRandomElectives(int howMany, KnowledgeLevel knowledgeLevel, UserRole userRole, CarouselGroup carouselGroup) {

        CarouselOrder carouselOrder = carouselGroup.addOrder(userRole);
        List<CarouselOrderItem> carouselOrderItems = carouselOrder.getOrderItems();

        Set<WorkProjectSeriesSchema> optionalCourse = courseCache.getOptionalCourses(knowledgeLevel);

        int yearGroupInt = knowledgeLevel.getLevelOrdinal();

        switch (yearGroupInt) {
            case 9 -> {
                List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = new ArrayList<>();
//                ServiceProductCycleSchema englishCourse = courseCache.getCourse(knowledgeLevel, AcademicConstants.ENGLISH);
//                addToOrder(howMany + 1, carouselOrder, englishCourse);
                for (WorkProjectSeriesSchema course : optionalCourse) {
                    String subjectName = course.getWorkTaskType().getKnowledgeDomain().getName();
                    if (!GCSEpools.containsKey(subjectName))
                        continue;
                    for (int i = 0; i < GCSEpools.get(subjectName); i++) {
                        workProjectSeriesSchemaList.add(course);
                    }
                }
                Set<WorkProjectSeriesSchema> coursesToReturn = new HashSet<>();
                Collections.shuffle(workProjectSeriesSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !workProjectSeriesSchemaList.isEmpty()) {
                    WorkProjectSeriesSchema nextWorkProjectSeriesSchema = workProjectSeriesSchemaList.remove(0);
                    if (!coursesToReturn.contains(nextWorkProjectSeriesSchema)) {
                        coursesToReturn.add(nextWorkProjectSeriesSchema);
                        addToOrder(howMany /* English is now extra */, carouselOrder, nextWorkProjectSeriesSchema);
                    }
                }

                return carouselOrder;
            }

            case 10, 11 -> {
                List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = new ArrayList<>();
                for (WorkProjectSeriesSchema course : optionalCourse) {
                    String subjectName = course.getWorkTaskType().getKnowledgeDomain().getName();
                    if (!GCSEpools.containsKey(subjectName))
                        continue;
                    for (int i = 0; i < GCSEpools.get(subjectName); i++) {
                        workProjectSeriesSchemaList.add(course);
                    }
                }
                Set<WorkProjectSeriesSchema> coursesToReturn = new HashSet<>();
                Collections.shuffle(workProjectSeriesSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !workProjectSeriesSchemaList.isEmpty()) {
                    WorkProjectSeriesSchema nextWorkProjectSeriesSchema = workProjectSeriesSchemaList.remove(0);
                    if (!coursesToReturn.contains(nextWorkProjectSeriesSchema)) {
                        coursesToReturn.add(nextWorkProjectSeriesSchema);
                        addToOrder(howMany, carouselOrder, nextWorkProjectSeriesSchema);
                    }
                }

                return carouselOrder;
            }
            case 12, 13 -> {
                // Build a weighted list of every course;
                List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = new ArrayList<>();
                optionalCourse.forEach(course -> {
                            Map<String, Integer> mapContainingCourse = null;
                            String subjectName = course.getWorkTaskType().getKnowledgeDomain().getName();
                            if (ALevelPools1.containsKey(subjectName)) mapContainingCourse = ALevelPools1;
                            else if (ALevelPools2.containsKey(subjectName)) mapContainingCourse = ALevelPools2;
                            else if (ALevelPools3.containsKey(subjectName)) mapContainingCourse = ALevelPools3;
                            if (mapContainingCourse != null) {
                                if (subjectName.equalsIgnoreCase("maths")) subjectName = checkWhichKindOfMaths(course);
                                for (int i = 0; i < mapContainingCourse.get(subjectName); i++) {
                                    workProjectSeriesSchemaList.add(course);
                                }
                            }
                        }
                );

                // Churn through the list until we get enough courses in our set.
                Set<WorkProjectSeriesSchema> coursesToReturn = new LinkedHashSet<>();
                Collections.shuffle(workProjectSeriesSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !workProjectSeriesSchemaList.isEmpty()) {
                    WorkProjectSeriesSchema nextWorkProjectSeriesSchema = workProjectSeriesSchemaList.remove(0);
                    String courseName = nextWorkProjectSeriesSchema.getName();
                    String domainName = nextWorkProjectSeriesSchema.getKnowledgeDomain().getName();
                    if (coursesToReturn.contains(nextWorkProjectSeriesSchema)) continue;
                    coursesToReturn.add(nextWorkProjectSeriesSchema);
                    if (domainName.equals(MATHS) && !courseName.contains("Further")) {
                        workProjectSeriesSchemaList.removeIf(course -> {
                            String otherKnowledgeDomain = course.getKnowledgeDomain().getName();
                            return otherKnowledgeDomain.equals(MATHS);
                        });
                    } else if (domainName.equals(MATHS) && courseName.contains("Maths 1")) {
                        workProjectSeriesSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(" " + MATHS) && !courseDescription.contains("Further");
                        });
                        WorkProjectSeriesSchema fMaths2 = workProjectSeriesSchemaList.stream().filter(course ->
                                        course.getName().contains(AcademicConstants.FURTHER_MATHS_2))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, coursesToReturn, fMaths2);
                    } else if (domainName.equals(MATHS) && courseName.contains("Maths 2")) {
                        workProjectSeriesSchemaList.removeIf(course -> {
                            String otherCourseName = course.getName();
                            return otherCourseName.contains(" " + MATHS) && !otherCourseName.contains("Further");
                        });
                        WorkProjectSeriesSchema fMaths1 = workProjectSeriesSchemaList.stream().filter(course ->
                                        course.getName().contains(AcademicConstants.FURTHER_MATHS_1))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, coursesToReturn, fMaths1);
                    }
                }
                // Make sure we have only one of: Maths, both Further Maths options, or neither.
                coursesToReturn.forEach(course -> addToOrder(howMany, carouselOrder, course));

                return carouselOrder;
            }
            default -> throw new IllegalArgumentException("Year group not supported for electives.");
        }
    }

    private String checkWhichKindOfMaths(WorkProjectSeriesSchema workProjectSeriesSchema) {
        if (workProjectSeriesSchema.getName().toLowerCase().contains("further maths 1"))
            return AcademicConstants.FURTHER_MATHS_1;
        if (workProjectSeriesSchema.getName().toLowerCase().contains("further maths 2"))
            return AcademicConstants.FURTHER_MATHS_2;
        else return MATHS;
    }

    private void replaceNonFMathsSubject(int howMany, Set<WorkProjectSeriesSchema> coursesToReturn, WorkProjectSeriesSchema fMaths) {
        if (coursesToReturn.size() <= howMany) {
            Optional<WorkProjectSeriesSchema> courseNotMaths = coursesToReturn.stream().filter(course -> {
                String courseDescription = course.getName();
                return !courseDescription.contains(AcademicConstants.FURTHER_MATHS_1) && !courseDescription.contains(AcademicConstants.FURTHER_MATHS_2);
            }).findFirst();
            courseNotMaths.ifPresent(coursesToReturn::remove);
        }
        coursesToReturn.add(fMaths);
    }

    private static void addToOrder(int howMany, CarouselOrder carouselOrder, WorkProjectSeriesSchema nextWorkProjectSeriesSchema) {
        CarouselOrderItem carouselOrderItem = new CarouselOrderItem(carouselOrder, nextWorkProjectSeriesSchema);

        if (carouselOrder.getOrderItems().size() > howMany) {
            carouselOrderItem.setActive(false);
        }
    }


}
