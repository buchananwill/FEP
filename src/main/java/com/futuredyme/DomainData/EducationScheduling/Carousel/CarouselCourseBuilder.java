package com.futuredyme.DomainData.EducationScheduling.Carousel;

import com.futuredyme.Generic.Data.ServiceScheduling.Schema.Builder;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Generic.Data.Services.ServiceProductType;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;

import java.util.List;

public class CarouselCourseBuilder {
    private final Builder builder;
    public CarouselCourseBuilder(ServiceProductType serviceProductType) {

        this.builder = new Builder(serviceProductType);

        
        builder.setAllocationType(AllocationType.YEAR_GROUP);

    }

    public CarouselCourseBuilder setStudentTeacherRatio(float studentTeacherRatio) {
        builder.setUserToProviderRatio(studentTeacherRatio);
        return this;
    }

    public CarouselCourseBuilder setLessonTokens(List<Integer> lessonTokenList) {
        builder.setDeliveryAllocation(lessonTokenList);
        return this;
    }

    public ServiceProductSeriesSchema getCourse(){
        return builder.build();
    }


}
