package com.futuredyme.REST.AcademicScheduling;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.REST.AcademicScheduling.DTO.*;
import com.futuredyme.REST.AcademicScheduling.Services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;


@RestController
@RequestMapping("/api/academic")
public class AcademicController {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private StudentService studentService;
    @Autowired
    private ScheduleService scheduleService;
    @Autowired
    private ElectiveService electiveService;
    @Autowired
    private AuthenticationService authenticationService;
    @Autowired
    private PremisesService premisesService;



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
        return StudentService.getYearGroupDTOs(yearGroups);
    }

    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Integer id) {
        Integer instanceId = (id == null || id <=0 ) ? 1 : id;
        return scheduleService.getScheduleInstance(instanceId);
    }

    @GetMapping("/electives-stored")
    public List<List<ElectiveDTO>> getElectivesStored(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return ElectiveService.getElectiveCarouselStoredMappings(yearGroup);
    }


    @GetMapping("/electives-yeargroup-with-all-students/{yearGroupIntRank}")
    public YearGroupWithElectivesDTO getElectivesYearGroupWithAllStudents(@PathVariable Integer yearGroupIntRank) {
        System.out.println("Request logged" + yearGroupIntRank);
        return ElectiveService.getYearGroupWithElectives(yearGroupIntRank);
    }

    @PutMapping("/electives/option-block-assignments")
    public Map<Long, List<ElectivePreferenceDTO>> putUpdatedCarouselAssignments(@RequestBody Map<Long, List<ElectivePreferenceDTO>> updatedCarouselAssignments) {
        return ElectiveService.putCarouselAssignments(updatedCarouselAssignments);

    }


    @GetMapping("/electives-default")
    public List<List<ElectiveDTO>> getElectivesDefault(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return ElectiveService.getElectiveCarouselDefaultMappings(yearGroup);
    }
    @PostMapping("/class-rooms")
    public List<ClassRoomDTO> getClassRooms() {
        return PremisesService.getClassRooms();
    }

    @GetMapping("/courses")
    public List<ServiceProductCycleSchema> getCourses() {
        return AcademicDataService.getCourses();
    }

    @GetMapping("/all-subjects-contact-time")
    public AllSubjectsContactTimeDTO getAllSubjectsContactTime() {
        return CycleMetricsService.getAllSubjectsContactTimeDTO();

    }

    @GetMapping("/single-subject-per-year-group-contact-time")
    public NamedNumberRecord getSingleSubjectPerYearGroupContactTime(@RequestParam(value = "subjectName") String subjectName) {
        return CycleMetricsService.getSingleServiceProductCategoryContactTimeBreakdown(subjectName);
    }
    @GetMapping("/all-subjects-per-year-group-contact-time")
    public List<NamedNumberRecord> getAllSubjectPerYearGroupContactTime() {
        return CycleMetricsService.getAllServiceProductCategoryContactTimeBreakdowns();
    }

    // TODO Replace un-typed object and anonymous inner class with proper type definition.
    @GetMapping("/get-all-periods-in-cycle")
    public TabularDTO<String, PeriodDTO> getAllPeriodsInCycle() {
        return ScheduleService.getAllPeriodsInCycle();
    }


}
