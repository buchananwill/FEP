package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.Builder;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.List;

public class CarouselCourseBuilder {
    private final Builder builder;
    public CarouselCourseBuilder(ServiceProductGroup serviceProductGroup, ServiceProductType serviceProductType) {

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
