package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.EducationScheduling.Course.Builder;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarouselCourseBuilder {
    private final Builder builder;
    private static final Map<ServiceProductGroup, ServiceProductType> academicLevelToCurriculumMap = new HashMap<>();
    public CarouselCourseBuilder(ServiceProductGroup serviceProductGroup) {
        ServiceProductType serviceProductType = academicLevelToCurriculumMap.computeIfAbsent(serviceProductGroup, k -> new ServiceProductType(CarouselCycleFactory.CAROUSEL));
        this.builder = new Builder(serviceProductType);
        this.builder.setServiceProductGroup(serviceProductGroup);
        
        builder.setAllocationType(AllocationType.YEAR_GROUP);

    }

    public CarouselCourseBuilder setStudentTeacherRatio(float studentTeacherRatio) {
        builder.setTeachersPerStudentBox(studentTeacherRatio);
        return this;
    }

    public CarouselCourseBuilder setLessonTokens(List<Integer> lessonTokenList) {
        builder.setLessonTokens(lessonTokenList);
        return this;
    }

    public ServiceProductCycleSchema getCourse(){
        return builder.build();
    }


}
