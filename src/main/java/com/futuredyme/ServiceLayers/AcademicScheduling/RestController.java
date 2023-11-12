package com.futuredyme.ServiceLayers.AcademicScheduling;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.*;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;


@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/academic")
@Profile("update")
public class RestController {



    public RestController(StudentService studentService, ScheduleService scheduleService, ElectiveService electiveService, AuthenticationService authenticationService, PremisesService premisesService, AcademicDataService academicDataService, CycleMetricsService cycleMetricsService) {
        this.studentService = studentService;
        this.scheduleService = scheduleService;
        this.electiveService = electiveService;
        this.authenticationService = authenticationService;
        this.premisesService = premisesService;
        this.academicDataService = academicDataService;
        this.cycleMetricsService = cycleMetricsService;
    }

    private final StudentService studentService;

    private final ScheduleService scheduleService;

    private final ElectiveService electiveService;

    private final AuthenticationService authenticationService;

    private final PremisesService premisesService;

    private final AcademicDataService academicDataService;

    private final CycleMetricsService cycleMetricsService;



    @GetMapping("/students")
    public List<StudentDTO> getStudents(@RequestParam(value = "q", required = false) String q) {
        if (q != null && !q.isEmpty()) {
            return studentService.getStudentsByName(q);
        } else {
            return studentService.getStudents();
        }
    }

    @RequestMapping("/students-by-party-ids")
    public List<StudentDTO> getStudentsByPartyIDs(@RequestBody List<Long> studentIDlist) throws IOException {

        return StudentService.getStudentsByPartyID(studentIDlist);
    }

    @GetMapping("/yeargroups")
    public List<YearGroupDTO> getYearGroups(@RequestParam(value = "yearGroups", required = false) List<Integer> yearGroups) {
        return studentService.getYearGroupDTOs(yearGroups);
    }

    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Integer id) {
        Integer instanceId = (id == null || id <=0 ) ? 1 : id;
        return scheduleService.getScheduleInstance(instanceId);
    }

    @GetMapping("/electives-stored")
    public List<List<ElectiveDTO>> getElectivesStored(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return electiveService.getElectiveCarouselStoredMappings(studentService, yearGroup);
    }


    @GetMapping("/electives-yeargroup-with-all-students/{yearGroupIntRank}")
    public YearGroupWithElectivesDTO getElectivesYearGroupWithAllStudents(@PathVariable Integer yearGroupIntRank) {
        System.out.println("Request logged" + yearGroupIntRank);
        return electiveService.getYearGroupWithElectives(yearGroupIntRank);
    }

    @PutMapping("/electives/option-block-assignments")
    public Map<Long, List<ElectivePreferenceDTO>> putUpdatedCarouselAssignments(@RequestBody Map<Long, List<ElectivePreferenceDTO>> updatedCarouselAssignments) {
        return electiveService.putCarouselAssignments(updatedCarouselAssignments);

    }


    @GetMapping("/electives-default")
    public List<List<ElectiveDTO>> getElectivesDefault(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return electiveService.getElectiveCarouselDefaultMappings(studentService, yearGroup);
    }
    @PostMapping("/class-rooms")
    public List<ClassRoomDTO> getClassRooms() {
        return premisesService.getClassRooms();
    }

    @GetMapping("/courses")
    public List<ServiceProductCycleSchema> getCourses() {
        return academicDataService.getCourses();
    }

//    @GetMapping("/all-subjects-contact-time")
//    public AllSubjectsContactTimeDTO getAllSubjectsContactTime() {
//        return cycleMetricsService.getAllSubjectsContactTimeDTO();
//
//    }

//    @GetMapping("/single-subject-per-year-group-contact-time")
//    public NamedNumberRecord getSingleSubjectPerYearGroupContactTime(@RequestParam(value = "subjectName") String subjectName) {
//        return cycleMetricsService.getSingleServiceProductCategoryContactTimeBreakdown(subjectName);
//    }
//    @GetMapping("/all-subjects-per-year-group-contact-time")
//    public List<NamedNumberRecord> getAllSubjectPerYearGroupContactTime() {
//        return cycleMetricsService.getAllServiceProductCategoryContactTimeBreakdowns();
//    }

    // TODO Replace un-typed object and anonymous inner class with proper type definition.
    @GetMapping("/get-all-periods-in-cycle")
    public TabularDTO<String, PeriodDTO> getAllPeriodsInCycle() {
        return scheduleService.getAllPeriodsInCycle();
    }

    @GetMapping("/get-person")
    public Person getPerson() {
        return studentService.getPerson();
    }

    @GetMapping("/get-all-lesson-cycles")
    public List<LessonCycleDTO> getAllLessonCycles() {
        return scheduleService.getAllLessonCycles();
    }


}
