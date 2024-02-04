package com.futuredyme.DomainData.EducationScheduling.Carousel;

import com.futuredyme.Generic.Data.ServiceScheduling.Schema.Builder;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTaskType;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;

import java.util.List;

public class CarouselCourseBuilder {
    private final Builder builder;
    public CarouselCourseBuilder(WorkTaskType workTaskType) {

        this.builder = new Builder(workTaskType);

        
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

    public WorkProjectSeriesSchema getCourse(){
        return builder.build();
    }


}
