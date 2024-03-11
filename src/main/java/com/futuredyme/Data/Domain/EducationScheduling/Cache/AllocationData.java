package com.futuredyme.Data.Domain.EducationScheduling.Cache;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactoryRegistry;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.ServiceProductCycleCache;
import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;

/*
 * AllocationData Class Review:
 *
 * 1. Immutability:
 *    - The class currently allows all its member fields to be changed via setters.
 *      This could make the object mutable, possibly causing thread-safety issues or logical errors.
 *      Consider initializing these values via the constructor to make them final, or at least reduce the number of setters.
 *
 * 2. Consistent Initialization:
 *    - You initialize LessonCycleRegistry and TimetableQuery in the constructor but have setters for
 *      other fields like CourseRegistry and StudentRegistry.
 *      It might be good to align these strategies unless there's a specific reason to differ.
 *
 * 3. Access Control:
 *    - All your methods are public. While this may be necessary, ensure you're not exposing more
 *      than you intend to. Also, it's good practice to minimize the visibility of classes and members
 *      until they actually need to be exposed.
 *
 * 4. Validation:
 *    - There doesn't appear to be any validation when setting the fields. Depending on the integrity
 *      requirements of your application, you may want to validate the inputs before setting them.
 *
 * 5. Null Safety:
 *    - The setters and constructors don't seem to have any null checks. If these fields should not be null,
 *      then these checks could add another layer of security to your data object.
 *
 * 6. Documentation:
 *    - I don't see any comments or Javadoc. As this class serves a nexus role for the whole scheduling
 *      subsystem, some explanatory comments might help future developers understand its role and usage.
 *
 * 7. Method Organization:
 *    - Typically, Java convention is to keep constructors at the top, followed by public methods and then private methods.
 *      However, this is more of a style guide convention, so not a high-priority issue.
 */


public class AllocationData {

    private CourseCache courseCache;
    private ServiceProductCycleCache lessonCycles;
    private PersonCache personCache;
    private CycleBoxCache cycleBoxCache;
    private TimetableQuery timetableQuery;
    private CycleFactoryRegistry cycleFactoryRegistry;

    public AllocationData(ServiceProductCycleCache lessonCycles, TimetableQuery timetableQuery) {
        setLessonCycles(lessonCycles);
        setTimetableQuery(timetableQuery);
    }


    public void setStudents(PersonCache personCache) {
        this.personCache = personCache;
    }

    public CourseCache getCoursePresets() {
        return courseCache;
    }

    public AllocationData setCoursePresets(CourseCache courseCache) {
        this.courseCache = courseCache;
        return this;
    }

    public ServiceProductCycleCache getWorkProjectSeriesCache() {
        return lessonCycles;
    }



    public PersonCache getStudentRegistry() {
        return personCache;
    }

    public void setStudentRegistry(PersonCache personCache) {
        this.personCache = personCache;
    }

    public CycleBoxCache getCycleBoxRegistry() {
        return cycleBoxCache;
    }

    public void setCycleBoxRegistry(CycleBoxCache cycleBoxCache) {
        this.cycleBoxCache = cycleBoxCache;
    }

    public void setLessonCycles(ServiceProductCycleCache lessonCycles) {
        this.lessonCycles = lessonCycles;
    }

    public TimetableQuery getTimetableQuery() {
        return timetableQuery;
    }

    public void setTimetableQuery(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public CycleFactoryRegistry getFactoryRegistry() {
        return cycleFactoryRegistry;
    }

    public AllocationData setFactoryRegistry(CycleFactoryRegistry cycleFactoryRegistry) {
        this.cycleFactoryRegistry = cycleFactoryRegistry;
        return this;
    }
}
