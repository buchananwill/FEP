package com.futuredyme.DomainData.EducationScheduling.Carousel;

import com.futuredyme.GenericData.Schema.Builder;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;

import java.util.List;

public class CarouselCourseBuilder {
    private final Builder builder;
    public CarouselCourseBuilder(ServiceProductType serviceProductType) {

        this.builder = new Builder(serviceProductType);

        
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
