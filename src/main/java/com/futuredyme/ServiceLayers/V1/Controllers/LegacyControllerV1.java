package com.futuredyme.ServiceLayers.V1.Controllers;

import com.futuredyme.Dto.Bespoke.*;
import com.futuredyme.Dto.Generic.Parameterized.TabularDTO;
import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.ServiceLayers.V1.Services.ElectiveService;
import com.futuredyme.ServiceLayers.V1.Services.ScheduleService;
import com.futuredyme.ServiceLayers.V1.Services.StudentService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.futuredyme.AcademicServer.UPDATE_ACADEMIC;


@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/academic")
@Profile(UPDATE_ACADEMIC)
public class LegacyControllerV1 {


    private final StudentService studentService;
    private final ScheduleService scheduleService;
    private final ElectiveService electiveService;


    public LegacyControllerV1(StudentService studentService, ScheduleService scheduleService, ElectiveService electiveService) {
        this.studentService = studentService;
        this.scheduleService = scheduleService;
        this.electiveService = electiveService;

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
        Long instanceId = (id == null || id <= 0) ? 1L : id;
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
        if (swapData.size() != 3)
            throw new IllegalArgumentException("Must receive one schedule ID and two Period IDs.");
        return scheduleService.invertPeriodsInADouble(swapData);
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
        System.out.println("scheduleId: {" + scheduleId + "} \n studentId: {" + studentId + "}");
        return scheduleService.getServiceProductEnrollments(scheduleId, studentId);

    }


}
