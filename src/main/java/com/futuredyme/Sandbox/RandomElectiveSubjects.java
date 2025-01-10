package com.futuredyme.Sandbox;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;

import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.MATHS;

public class RandomElectiveSubjects {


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

    public RandomElectiveSubjects() {
        this.GCSEpools.putAll(GCSEpools1);
        this.GCSEpools.putAll(GCSEpools2);

    }

    public CarouselOrder getControlledRandomElectives(int howMany, KnowledgeLevel knowledgeLevel, UserRole userRole, CarouselGroup carouselGroup) {

        CarouselOrder carouselOrder = carouselGroup.addOrder(userRole);

        List<WorkSchema> optionalCourse = carouselGroup.getOptionSchemas();

        int yearGroupInt = knowledgeLevel.getLevelOrdinal();

        switch (yearGroupInt) {
            case 9, 10, 11 -> {
                List<WorkSchema> workSchemaList = new ArrayList<>();
                for (WorkSchema course : optionalCourse) {
                    String subjectName = course.getWorkType().getKnowledgeDomain().getName();
                    if (!GCSEpools.containsKey(subjectName))
                        continue;
                    for (int i = 0; i < GCSEpools.get(subjectName); i++) {
                        workSchemaList.add(course);
                    }
                }
                Set<WorkSchema> coursesToReturn = new HashSet<>();
                Collections.shuffle(workSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !workSchemaList.isEmpty()) {
                    WorkSchema nextWorkSchema = workSchemaList.remove(0);
                    if (!coursesToReturn.contains(nextWorkSchema)) {
                        coursesToReturn.add(nextWorkSchema);
                        addToOrder(howMany /* English is now extra */, carouselOrder, nextWorkSchema);
                    }
                }

                return carouselOrder;
            }

            case 12, 13 -> {
                // Build a weighted list of every course;
                List<WorkSchema> workSchemaList = new ArrayList<>();
                optionalCourse.forEach(course -> {
                            Map<String, Integer> mapContainingCourse = null;
                            String subjectName = course.getWorkType().getKnowledgeDomain().getName();
                            if (ALevelPools1.containsKey(subjectName)) mapContainingCourse = ALevelPools1;
                            else if (ALevelPools2.containsKey(subjectName)) mapContainingCourse = ALevelPools2;
                            else if (ALevelPools3.containsKey(subjectName)) mapContainingCourse = ALevelPools3;
                            if (mapContainingCourse != null) {
                                if (subjectName.equalsIgnoreCase("maths")) subjectName = checkWhichKindOfMaths(course);
                                for (int i = 0; i < mapContainingCourse.get(subjectName); i++) {
                                    workSchemaList.add(course);
                                }
                            }
                        }
                );

                // Churn through the list until we get enough courses in our set.
                Set<WorkSchema> coursesToReturn = new LinkedHashSet<>();
                Collections.shuffle(workSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !workSchemaList.isEmpty()) {
                    WorkSchema nextWorkSchema = workSchemaList.remove(0);
                    String courseName = nextWorkSchema.getName();
                    String domainName = nextWorkSchema.getKnowledgeDomain().getName();
                    if (coursesToReturn.contains(nextWorkSchema)) continue;
                    coursesToReturn.add(nextWorkSchema);
                    if (domainName.equals(MATHS) && !courseName.contains("Further")) {
                        workSchemaList.removeIf(course -> {
                            String otherKnowledgeDomain = course.getKnowledgeDomain().getName();
                            return otherKnowledgeDomain.equals(MATHS);
                        });
                    } else if (domainName.equals(MATHS) && courseName.contains("Maths 1")) {
                        workSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(" " + MATHS) && !courseDescription.contains("Further");
                        });
                        WorkSchema fMaths2 = workSchemaList.stream().filter(course ->
                                        course.getName().contains(AcademicConstants.FURTHER_MATHS_2))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, coursesToReturn, fMaths2);
                    } else if (domainName.equals(MATHS) && courseName.contains("Maths 2")) {
                        workSchemaList.removeIf(course -> {
                            String otherCourseName = course.getName();
                            return otherCourseName.contains(" " + MATHS) && !otherCourseName.contains("Further");
                        });
                        WorkSchema fMaths1 = workSchemaList.stream().filter(course ->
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

    private String checkWhichKindOfMaths(WorkSchema workSchema) {
        if (workSchema.getName().toLowerCase().contains("further maths 1"))
            return AcademicConstants.FURTHER_MATHS_1;
        if (workSchema.getName().toLowerCase().contains("further maths 2"))
            return AcademicConstants.FURTHER_MATHS_2;
        else return MATHS;
    }

    private void replaceNonFMathsSubject(int howMany, Set<WorkSchema> coursesToReturn, WorkSchema fMaths) {
        if (coursesToReturn.size() <= howMany) {
            Optional<WorkSchema> courseNotMaths = coursesToReturn.stream().filter(course -> {
                String courseDescription = course.getName();
                return !courseDescription.contains(AcademicConstants.FURTHER_MATHS_1) && !courseDescription.contains(AcademicConstants.FURTHER_MATHS_2);
            }).findFirst();
            courseNotMaths.ifPresent(coursesToReturn::remove);
        }
        coursesToReturn.add(fMaths);
    }

    private static void addToOrder(int howMany, CarouselOrder carouselOrder, WorkSchema nextWorkSchema) {
        CarouselOrderItem carouselOrderItem = carouselOrder.addItem(nextWorkSchema);

        if (carouselOrder.getOrderItems().size() > howMany) {
            carouselOrderItem.setActive(false);
        }
    }


}
