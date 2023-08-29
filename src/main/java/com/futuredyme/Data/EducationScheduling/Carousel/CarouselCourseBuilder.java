package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.EducationScheduling.Cycle.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.List;

public class CarouselCourseBuilder {
    private final Course.Builder builder;
    public CarouselCourseBuilder(AcademicLevel academicLevel) {
        Curriculum curriculum = new Curriculum(CarouselFactory.CAROUSEL, academicLevel);
        this.builder = new Course.Builder(curriculum);
        
        builder.setAllocationType(AllocationType.YEAR_GROUP_INTERSECTION);

    }

    public CarouselCourseBuilder setTeacherStudentRatio(int teachersPerStudentRatio) {
        builder.setTeachersPerStudentBox(teachersPerStudentRatio);
        return this;
    }

    public CarouselCourseBuilder setLessonTokens(List<Integer> lessonTokenList) {
        builder.setLessonTokens(lessonTokenList);
        return this;
    }

    public Course getCourse(){
        return builder.build();
    }


}
