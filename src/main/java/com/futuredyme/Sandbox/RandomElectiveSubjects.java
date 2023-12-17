package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;

import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.MATHS;

public class RandomElectiveSubjects {
    private final CourseCache courseCache;

    private final static Map<String, Integer> GCSEpools = Map.of(
            AcademicConstants.RS, 174,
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

    }

    public ServiceProductCycleOrder getControlledRandomElectives(int howMany, KnowledgeLevel knowledgeLevel, UserPartyRole userPartyRole) {

        ServiceProductCycleOrder serviceProductCycleOrder = new ServiceProductCycleOrder(userPartyRole);
        List<ServiceProductCycleOrderItem> serviceProductCycleOrderItems = serviceProductCycleOrder.getOrderItems();

        Set<ServiceProductCycleSchema> optionalCourse = courseCache.getOptionalCourses(knowledgeLevel);

        int yearGroupInt = knowledgeLevel.getLevelOrdinal();

        switch (yearGroupInt) {
            case 9 -> {
                List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>();
                ServiceProductCycleSchema englishCourse = courseCache.getCourse(knowledgeLevel, AcademicConstants.ENGLISH);
                addToOrder(howMany + 1, serviceProductCycleOrder, englishCourse);
                for (ServiceProductCycleSchema course : optionalCourse) {
                    String subjectName = course.getServiceProductType().getKnowledgeDomain().getName();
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
                        addToOrder(howMany + 1 /* English is now extra */, serviceProductCycleOrder, nextServiceProductCycleSchema);
                    }
                }

                return serviceProductCycleOrder;
            }

            case 10, 11 -> {
                List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>();
                for (ServiceProductCycleSchema course : optionalCourse) {
                    String subjectName = course.getServiceProductType().getKnowledgeDomain().getName();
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
                        addToOrder(howMany, serviceProductCycleOrder, nextServiceProductCycleSchema);
                    }
                }

                return serviceProductCycleOrder;
            }
            case 12, 13 -> {
                // Build a weighted list of every course;
                List<ServiceProductCycleSchema> serviceProductCycleSchemaList = new ArrayList<>();
                optionalCourse.forEach(course -> {
                            Map<String, Integer> mapContainingCourse = null;
                            String subjectName = course.getServiceProductType().getKnowledgeDomain().getName();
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
                Set<ServiceProductCycleSchema> coursesToReturn = new LinkedHashSet<>();
                Collections.shuffle(serviceProductCycleSchemaList);
                while (coursesToReturn.size() < optionalCourse.size() && !serviceProductCycleSchemaList.isEmpty()) {
                    ServiceProductCycleSchema nextServiceProductCycleSchema = serviceProductCycleSchemaList.remove(0);
                    String courseName = nextServiceProductCycleSchema.getName();
                    String domainName = nextServiceProductCycleSchema.getKnowledgeDomain().getName();
                    if (coursesToReturn.contains(nextServiceProductCycleSchema)) continue;
                    coursesToReturn.add(nextServiceProductCycleSchema);
                    if (domainName.equals(MATHS) && !courseName.contains("Further")) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String otherKnowledgeDomain = course.getKnowledgeDomain().getName();
                            return otherKnowledgeDomain.equals(MATHS);
                        });
                    } else if (domainName.equals(MATHS) && courseName.contains("Maths 1")) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String courseDescription = course.getName();
                            return courseDescription.contains(" " + MATHS) && !courseDescription.contains("Further");
                        });
                        ServiceProductCycleSchema fMaths2 = serviceProductCycleSchemaList.stream().filter(course ->
                                        course.getName().contains(AcademicConstants.FURTHER_MATHS_2))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, coursesToReturn, fMaths2);
                    } else if (domainName.equals(MATHS) && courseName.contains("Maths 2")) {
                        serviceProductCycleSchemaList.removeIf(course -> {
                            String otherCourseName = course.getName();
                            return otherCourseName.contains(" " + MATHS) && !otherCourseName.contains("Further");
                        });
                        ServiceProductCycleSchema fMaths1 = serviceProductCycleSchemaList.stream().filter(course ->
                                        course.getName().contains(AcademicConstants.FURTHER_MATHS_1))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, coursesToReturn, fMaths1);
                    }
                }
                // Make sure we have only one of: Maths, both Further Maths options, or neither.
                coursesToReturn.forEach(course -> addToOrder(howMany, serviceProductCycleOrder, course));

                return serviceProductCycleOrder;
            }
            default -> throw new IllegalArgumentException("Year group not supported for electives.");
        }
    }

    private String checkWhichKindOfMaths(ServiceProductCycleSchema serviceProductCycleSchema) {
        if (serviceProductCycleSchema.getName().toLowerCase().contains("further maths 1"))
            return AcademicConstants.FURTHER_MATHS_1;
        if (serviceProductCycleSchema.getName().toLowerCase().contains("further maths 2"))
            return AcademicConstants.FURTHER_MATHS_2;
        else return MATHS;
    }

    private void replaceNonFMathsSubject(int howMany, Set<ServiceProductCycleSchema> coursesToReturn, ServiceProductCycleSchema fMaths) {
        if (coursesToReturn.size() <= howMany) {
            Optional<ServiceProductCycleSchema> courseNotMaths = coursesToReturn.stream().filter(course -> {
                String courseDescription = course.getName();
                return !courseDescription.contains(AcademicConstants.FURTHER_MATHS_1) && !courseDescription.contains(AcademicConstants.FURTHER_MATHS_2);
            }).findFirst();
            courseNotMaths.ifPresent(coursesToReturn::remove);
        }
        coursesToReturn.add(fMaths);
    }

    private static void addToOrder(int howMany, ServiceProductCycleOrder serviceProductCycleOrder, ServiceProductCycleSchema nextServiceProductCycleSchema) {
        ServiceProductCycleOrderItem serviceProductCycleOrderItem = new ServiceProductCycleOrderItem(nextServiceProductCycleSchema, serviceProductCycleOrder);

        if (serviceProductCycleOrder.getOrderItems().size() > howMany) {
            serviceProductCycleOrderItem.setActive(false);
        }
    }


}
