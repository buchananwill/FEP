package com.futuredyme.ServiceLayers.Controllers.Academic;

import com.futuredyme.ServiceLayers.Dto.Bespoke.*;

import com.futuredyme.ServiceLayers.Dto.Generic.Parameterized.TabularDTO;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Utility.NameIdStringTuple;
import com.futuredyme.ServiceLayers.Dto.Generic.Utility.NamedNumberRecord;
import com.futuredyme.ServiceLayers.Services.Academic.*;
import com.futuredyme.ServiceLayers.Services.Generic.AuthenticationService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;


@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/academic")
@Profile(UPDATE_ACADEMIC)
public class RestController {



    private final StudentService studentService;
    private final ScheduleService scheduleService;
    private final ElectiveService electiveService;
    private final CycleMetricsService cycleMetricsService;


    public RestController(StudentService studentService, ScheduleService scheduleService, ElectiveService electiveService, AuthenticationService authenticationService, PremisesService premisesService, AcademicDataService academicDataService, CycleMetricsService cycleMetricsService) {
        this.studentService = studentService;
        this.scheduleService = scheduleService;
        this.electiveService = electiveService;
        this.cycleMetricsService = cycleMetricsService;

    }



    @GetMapping(value = "/students", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<StudentDTO> getStudents(@RequestParam(value = "q", required = false) String q) {
        System.out.println("Param: " + q);
        if (q != null && !q.isEmpty()) {
            return studentService.getStudentsByFirstOrLastName(q);
        } else {
            return studentService.getStudents();
        }

    }





    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Long id) {
        Long instanceId = (id == null || id <=0 ) ? 1L : id;
        return scheduleService.getScheduleInstance(instanceId);
    }

    @GetMapping("/carousel-groups")
    public List<CarouselGroupDto> getCarouselGroupList() {
        return electiveService.getCarouselGroupList();
    }


    @GetMapping("/electives-yeargroup-with-all-students/{carouselGroupId}")
    public YearGroupWithElectivesDTO getElectivesYearGroupWithAllStudents(@PathVariable String carouselGroupId) {
        System.out.println("Request logged" + carouselGroupId);
        return electiveService.getYearGroupWithElectives(carouselGroupId);
    }

    @PutMapping("/electives/option-block-assignments")
    public List<ElectivePreferenceDTO> putUpdatedCarouselAssignments(@RequestBody List<ElectivePreferenceDTO> updatedCarouselAssignments) {
        return electiveService.putCarouselAssignments(updatedCarouselAssignments);

    }

    @GetMapping("/electives/coAppearanceMatrix")
    public ResponseEntity<List<List<Integer>>> getCoAppearanceMatrix(@RequestParam Integer yearGroupCohort) {
        return electiveService.getCoAppearanceMatrix(yearGroupCohort);
    }




        @GetMapping("/all-subjects-contact-time")
    public AllSubjectsContactTimeDTO getAllSubjectsContactTime() {
        return cycleMetricsService.getAllSubjectsContactTimeDTO();

    }

    @GetMapping("/single-subject-per-year-group-contact-time")
    public NamedNumberRecord getSingleSubjectPerYearGroupContactTime(@RequestParam(value = "subjectName") String subjectName) {
        return cycleMetricsService.getSingleServiceProductCategoryContactTimeBreakdown(subjectName);
    }
    @GetMapping("/all-subjects-per-year-group-contact-time")
    public List<NamedNumberRecord> getAllSubjectPerYearGroupContactTime() {
        return cycleMetricsService.getAllServiceProductCategoryContactTimeBreakdowns();
    }


    @GetMapping("/get-all-periods-in-cycle")
    public TabularDTO<String, PeriodDTO> getAllPeriodsInCycle() {
        return scheduleService.getAllPeriodsInCycle();
    }


    @GetMapping("/get-all-lesson-cycles")
    public List<LessonCycleDTO> getAllLessonCycles(@RequestParam(value = "scheduleId") Long scheduleId) {
        return scheduleService.getAllLessonCycles(scheduleId);
    }

    @PutMapping("/swap-periods-in-schedule")
    public List<LessonCycleDTO> swapPeriodsInSchedule(@RequestBody List<Long> swapData) {
        if (swapData.size() != 3) throw new IllegalArgumentException("Must receive one schedule ID and two Period IDs.");



        return scheduleService.invertPeriodsInADouble(swapData);
    }

    @GetMapping("/get-build-metric-dto")
    public BuildMetricDto getBuildMetricDto(@RequestParam(value = "scheduleId") Long scheduleId) {
        return cycleMetricsService.getBuildMetricDto(scheduleId);
    }

    @GetMapping("/get-list-of-schedule-ids")
    public List<Long> getListOfScheduleIds() {
        return scheduleService.getListOfScheduleIds();
    }

    @GetMapping("/get-list-of-lesson-cycle-metrics-with-infinity-costs")
    public List<NameIdStringTuple> getListOfLessonCycleMetricsWithInfinityCosts(@RequestParam(value = "scheduleId") Integer scheduleId) {
        return cycleMetricsService.getListOfLessonCycleMetricsWithInfinityCosts(scheduleId);
    }

    @GetMapping(value = "/get-lesson-cycle-build-metric-summary", produces = MediaType.APPLICATION_JSON_VALUE)
    public LessonCycleMetricSummaryDTO getLessonCycleBuildMetricSummary(@RequestParam(value = "lessonCycleId") String lessonCycleId) {
        return cycleMetricsService.getLessonCycleBuildMetricSummary(lessonCycleId);
    }

    @PutMapping(value = "/electives/put-carousel-option-student-rotation")
    public List<ElectivePreferenceDTO> putCarouselOptionStudentRotation(@RequestBody OptionRotationDTO optionRotationDTO) {
        System.out.println("Student ID List :" + optionRotationDTO.studentIdList());
        System.out.println("Carousel Option List :" + optionRotationDTO.carouselOptionIdList());
        System.out.println("Rotation direction :" + optionRotationDTO.rotationDirection());
        return electiveService.rotationCarouselOptionEnrollments(optionRotationDTO);
    }

    @GetMapping(value = "/get-lesson-enrollments/{scheduleId}")
    public List<LessonEnrollmentDTO> getLessonEnrollments(@PathVariable Integer scheduleId, @RequestParam Integer studentId) {
        System.out.println("scheduleId: {"+scheduleId + "} \n studentId: {" + studentId + "}");
        return scheduleService.getServiceProductEnrollments(scheduleId, studentId);

    }


}
