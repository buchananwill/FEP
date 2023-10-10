package com.futuredyme.Functions.EducationScheduling.Carousel;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Builder;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Curriculum;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarouselCourseBuilder {
    private final Builder builder;
    private static final Map<AcademicLevel, Curriculum> academicLevelToCurriculumMap = new HashMap<>();
    public CarouselCourseBuilder(AcademicLevel academicLevel) {
        Curriculum curriculum = academicLevelToCurriculumMap.computeIfAbsent(academicLevel, k -> new Curriculum(CarouselFactory.CAROUSEL, academicLevel));
        this.builder = new Builder(curriculum);
        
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

    public Course getCourse(){
        return builder.build();
    }


}
