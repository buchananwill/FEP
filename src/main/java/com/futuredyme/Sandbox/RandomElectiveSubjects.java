package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrder;

import java.util.*;

import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class RandomElectiveSubjects {
    private final CoursePresets coursePresets;

    private final static Map<String, Integer> GCSEpools = Map.of(
            SubjectName.RS.toString(), 174,
            SubjectName.GEOGRAPHY.toString(), 127,
            SubjectName.GERMAN.toString(), 99,
            SubjectName.HISTORY.toString(), 128,
            SubjectName.FRENCH.toString(), 72,
            SubjectName.COMPUTING.toString(), 70,
            SubjectName.DESIGN_AND_T.toString(), 53,
            SubjectName.MUSIC.toString(), 48,
            SubjectName.ART.toString(), 26,
            SubjectName.LATIN.toString(), 26
    );

    private final static Map<String, Integer> ALevelPools1 = Map.of(
            SubjectName.CHEMISTRY.toString(), 134,
            SubjectName.PHYSICS.toString(), 128,
            SubjectName.BIOLOGY.toString(), 127,
            SubjectName.ECONOMICS.toString(), 101,
            SubjectName.MATHS.toString(), 400,
            SubjectName.FURTHER_MATHS_1.toString(), 80,
            SubjectName.FURTHER_MATHS_2.toString(), 80,
            SubjectName.COMPUTING.toString(), 46,
            SubjectName.GEOGRAPHY.toString(), 40,
            SubjectName.GP.toString(), 38
    );

    private final static Map<String, Integer> ALevelPools2 = Map.of(
            SubjectName.HISTORY.toString(), 35,
            SubjectName.PHILOSOPHY.toString(), 32,
            SubjectName.ENGLISH.toString(), 31,
            SubjectName.MUSIC.toString(), 19,
            SubjectName.CLASSICAL_CIV.toString(), 18,
            SubjectName.DESIGN_AND_T.toString(), 18,
            SubjectName.GERMAN.toString(), 18,
            SubjectName.FRENCH.toString(), 18,
            SubjectName.PE.toString(), 11,
            SubjectName.RS.toString(), 10
    );

    private final static Map<String, Integer> ALevelPools3 = Map.of(
            SubjectName.LATIN.toString(), 10,
            SubjectName.ART.toString(), 10
    );

    public RandomElectiveSubjects(CoursePresets coursePresets) {
        this.coursePresets = coursePresets;

    }

    public ServiceProductCycleOrder getControlledRandomElectives(int howMany, ServiceProductGroup serviceProductGroup) {

        ServiceProductCycleOrder serviceProductCycleOrder = new ServiceProductCycleOrder();
        List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems = serviceProductCycleOrder.getElectives();

        Set<ServiceProductCycleSchema> optionalCourse = coursePresets.getOptionalCourses(serviceProductGroup);

        int yearGroupInt = getYearGroupInt(serviceProductGroup);

        switch (yearGroupInt) {
            case 9, 10, 11 -> {
                List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>();
                for (ServiceProductCycleSchema course : optionalCourse) {
                    String subjectName = course.getServiceProductType().getProductBasis().getName();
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
                            String subjectName = course.getServiceProductType().getProductBasis().getName();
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
                    if (courseAlreadyChosen.contains(" " + SubjectName.MATHS)) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(SubjectName.FURTHER_MATHS_2.toString()) ||
                                    courseDescription.contains(SubjectName.FURTHER_MATHS_1.toString());
                        });
                    } else if (courseAlreadyChosen.contains(SubjectName.FURTHER_MATHS_1.toString())) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(" " + SubjectName.MATHS);
                        });
                        ServiceProductCycleSchema fMaths2 = serviceProductCycleSchemaList.stream().filter(course ->
                                        course.getName().contains(SubjectName.FURTHER_MATHS_2.toString()))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, serviceProductCycleOrderItems, coursesToReturn, fMaths2);
                    } else if (courseAlreadyChosen.contains(SubjectName.FURTHER_MATHS_2.toString())) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseName = course.getName();
                            return courseName.contains(" " + SubjectName.MATHS);
                        });
                        ServiceProductCycleSchema fMaths1 = serviceProductCycleSchemaList.stream().filter(course ->
                                        course.getName().contains(SubjectName.FURTHER_MATHS_1.toString()))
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
            return SubjectName.FURTHER_MATHS_1.toString();
        if (serviceProductCycleSchema.getName().toLowerCase().contains("further_maths_2"))
            return SubjectName.FURTHER_MATHS_2.toString();
        else return SubjectName.MATHS.toString();
    }

    private void replaceNonFMathsSubject(int howMany, List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems, Set<ServiceProductCycleSchema> coursesToReturn, ServiceProductCycleSchema fMaths2) {
        if (coursesToReturn.size() <= howMany) {
            Optional<ServiceProductCycleSchema> courseNotMaths = coursesToReturn.stream().filter(course -> {
                String courseDescription = course.getName();
                return !courseDescription.contains(SubjectName.FURTHER_MATHS_1.toString()) && !courseDescription.contains(SubjectName.FURTHER_MATHS_2.toString());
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
