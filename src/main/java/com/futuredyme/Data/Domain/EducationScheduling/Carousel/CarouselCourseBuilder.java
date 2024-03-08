package com.futuredyme.Data.Domain.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.Builder;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;

import java.util.List;

public class CarouselCourseBuilder {
    private final Builder builder;
    public CarouselCourseBuilder(WorkTaskType workTaskType) {

        this.builder = new Builder(workTaskType);

        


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
