package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;

import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.*;
import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class RandomElectiveSubjects {
    private final CoursePresets coursePresets;

    private final static Map<String, Integer> GCSEpools = Map.of(
            RS, 174,
            GEOGRAPHY, 127,
            GERMAN, 99,
            HISTORY, 128,
            FRENCH, 72,
            COMPUTING, 70,
            DESIGN_AND_T, 53,
            MUSIC, 48,
            ART, 26,
            LATIN, 26
    );

    private final static Map<String, Integer> ALevelPools1 = Map.of(
            CHEMISTRY, 134,
            PHYSICS, 128,
            BIOLOGY, 127,
            ECONOMICS, 101,
            MATHS, 400,
            FURTHER_MATHS_1, 80,
            FURTHER_MATHS_2, 80,
            COMPUTING, 46,
            GEOGRAPHY, 40,
            GP, 38
    );

    private final static Map<String, Integer> ALevelPools2 = Map.of(
            HISTORY, 35,
            PHILOSOPHY, 32,
            ENGLISH, 31,
            MUSIC, 19,
            CLASSICAL_CIV, 18,
            DESIGN_AND_T, 18,
            GERMAN, 18,
            FRENCH, 18,
            PE, 11,
            RS, 10
    );

    private final static Map<String, Integer> ALevelPools3 = Map.of(
            LATIN, 10,
            ART, 10
    );

    public RandomElectiveSubjects(CoursePresets coursePresets) {
        this.coursePresets = coursePresets;

    }

    public ServiceProductCycleOrder getControlledRandomElectives(int howMany, ServiceProductCategory serviceProductGroup) {

        ServiceProductCycleOrder serviceProductCycleOrder = new ServiceProductCycleOrder();
        List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems = serviceProductCycleOrder.getElectives();

        Set<ServiceProductCycleSchema> optionalCourse = coursePresets.getOptionalCourses(serviceProductGroup);

        int yearGroupInt = getYearGroupInt(serviceProductGroup);

        switch (yearGroupInt) {
            case 9, 10, 11 -> {
                List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>();
                for (ServiceProductCycleSchema course : optionalCourse) {
                    String subjectName = course.getServiceProductType().getProductCategory().getName();
                    if (!GCSEpools.containsKey(subjectName))
                        continue;
                    for (int i = 0; i < GCSEpools.get(subjectName); i++) {
                        serviceProductCycleSchemaList.add(course);
                    }
                }
                Set<ServiceProductCycleSchema> coursesToReturn = new HashSet<>();
                Collections.shuffle(serviceProductCycleSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !serviceProductCycleSchemaList.isEmpty()) {
                    ServiceProductCycleSchema nextServiceProductCycleSchema = serviceProductCycleSchemaList.remove(0);
                    if (!coursesToReturn.contains(nextServiceProductCycleSchema)) {
                        coursesToReturn.add(nextServiceProductCycleSchema);
                        addToElectivesList(howMany, serviceProductCycleOrderItems, nextServiceProductCycleSchema);
                    }
                }

                return serviceProductCycleOrder;
            }
            case 12, 13 -> {
                // Build a weighted list of every course;
                List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>();
                optionalCourse.forEach(course -> {
                            Map<String, Integer> mapContainingCourse = null;
                            String subjectName = course.getServiceProductType().getProductCategory().getName();
                            if (ALevelPools1.containsKey(subjectName)) mapContainingCourse = ALevelPools1;
                            else if (ALevelPools2.containsKey(subjectName)) mapContainingCourse = ALevelPools2;
                            else if (ALevelPools3.containsKey(subjectName)) mapContainingCourse = ALevelPools3;
                            if (mapContainingCourse != null) {
                                if (subjectName.equalsIgnoreCase("maths")) subjectName = checkWhichKindOfMaths(course);
                                for (int i = 0; i < mapContainingCourse.get(subjectName); i++) {
                                    serviceProductCycleSchemaList.add(course);
                                }
                            }
                        }
                );

                // Churn through the list until we get enough courses in our set.
                Set<ServiceProductCycleSchema> coursesToReturn = new HashSet<>();
                Collections.shuffle(serviceProductCycleSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !serviceProductCycleSchemaList.isEmpty()) {
                    ServiceProductCycleSchema nextServiceProductCycleSchema = serviceProductCycleSchemaList.remove(0);
                    if (coursesToReturn.contains(nextServiceProductCycleSchema)) continue;
                    coursesToReturn.add(nextServiceProductCycleSchema);
                    addToElectivesList(howMany, serviceProductCycleOrderItems, nextServiceProductCycleSchema);
                    String courseAlreadyChosen = nextServiceProductCycleSchema.getName();
                    if (courseAlreadyChosen.contains(" " + MATHS)) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(FURTHER_MATHS_2) ||
                                    courseDescription.contains(FURTHER_MATHS_1);
                        });
                    } else if (courseAlreadyChosen.contains(FURTHER_MATHS_1)) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(" " + MATHS);
                        });
                        ServiceProductCycleSchema fMaths2 = serviceProductCycleSchemaList.stream().filter(course ->
                                        course.getName().contains(FURTHER_MATHS_2))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, serviceProductCycleOrderItems, coursesToReturn, fMaths2);
                    } else if (courseAlreadyChosen.contains(FURTHER_MATHS_2)) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseName = course.getName();
                            return courseName.contains(" " + MATHS);
                        });
                        ServiceProductCycleSchema fMaths1 = serviceProductCycleSchemaList.stream().filter(course ->
                                        course.getName().contains(FURTHER_MATHS_1))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, serviceProductCycleOrderItems, coursesToReturn, fMaths1);
                    }
                }
                // Make sure we have only one of: Maths, both Further Maths options, or neither.

                return serviceProductCycleOrder;
            }
            default -> throw new IllegalArgumentException("Year group not supported for electives.");
        }
    }

    private String checkWhichKindOfMaths(ServiceProductCycleSchema serviceProductCycleSchema) {
        if (serviceProductCycleSchema.getName().toLowerCase().contains("further_maths_1"))
            return FURTHER_MATHS_1;
        if (serviceProductCycleSchema.getName().toLowerCase().contains("further_maths_2"))
            return FURTHER_MATHS_2;
        else return MATHS;
    }

    private void replaceNonFMathsSubject(int howMany, List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems, Set<ServiceProductCycleSchema> coursesToReturn, ServiceProductCycleSchema fMaths2) {
        if (coursesToReturn.size() <= howMany) {
            Optional<ServiceProductCycleSchema> courseNotMaths = coursesToReturn.stream().filter(course -> {
                String courseDescription = course.getName();
                return !courseDescription.contains(FURTHER_MATHS_1) && !courseDescription.contains(FURTHER_MATHS_2);
            }).findFirst();
            if (courseNotMaths.isPresent()) {
                coursesToReturn.remove(courseNotMaths.get());
                removeFromElectivesList(courseNotMaths.get(), serviceProductCycleOrderItems);
            }
        }
        coursesToReturn.add(fMaths2);
        addToElectivesList(howMany, serviceProductCycleOrderItems, fMaths2);
    }

    private void removeFromElectivesList(ServiceProductCycleSchema serviceProductCycleSchemaNotMaths, List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems) {
        ServiceProductCycleOrderItem serviceProductCycleOrderItem1 = serviceProductCycleOrderItems.stream().filter(elective -> elective.getserviceProductCycleSchema().equals(serviceProductCycleSchemaNotMaths)).findFirst().orElseThrow();
        serviceProductCycleOrderItems.remove(serviceProductCycleOrderItem1);
    }

    private static void addToElectivesList(int howMany, List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems, ServiceProductCycleSchema nextServiceProductCycleSchema) {
        serviceProductCycleOrderItems.add(new ServiceProductCycleOrderItem(nextServiceProductCycleSchema));
        if (serviceProductCycleOrderItems.size() > howMany) {
            serviceProductCycleOrderItems.get(serviceProductCycleOrderItems.size() - 1).setActive(false);
        }
    }


}
