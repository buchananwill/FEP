package com.futuredyme.ServiceLayers.WorkshopScheduling;

import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.*;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.MechanicDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ScheduleEventDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.*;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Services.CustomerService;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Services.EventsService;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Services.MechanicsService;
import com.futuredyme.ServiceProductTypeDto;
import com.futuredyme.UserRoleDto;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/academic")
@Profile("update-workshop")
public class RestController {


    private final WorkshopService workshopService;

    public RestController(CustomerService customerService, ScheduleService scheduleService, ElectiveService electiveService, WorkshopService workshopService, MechanicsService mechanicsService, EventsService eventsService, AuthenticationService authenticationService, PremisesService premisesService, AcademicDataService academicDataService, CycleMetricsService cycleMetricsService) {
        this.customerService = customerService;
        this.scheduleService = scheduleService;
        this.workshopService = workshopService;
        this.mechanicsService = mechanicsService;
        this.eventsService = eventsService;

        this.authenticationService = authenticationService;
        this.premisesService = premisesService;
        this.academicDataService = academicDataService;
        this.cycleMetricsService = cycleMetricsService;
    }

    private final CustomerService customerService;

    private final ScheduleService scheduleService;

    private final MechanicsService mechanicsService;

    private final EventsService eventsService;
    private final AuthenticationService authenticationService;

    private final PremisesService premisesService;

    private final AcademicDataService academicDataService;

    private final CycleMetricsService cycleMetricsService;



    @GetMapping(value = "/customers", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserRoleDto> getStudents(@RequestParam(value = "q", required = false) String q) {
        System.out.println("Param: " + q);
        if (q != null && !q.isEmpty()) {
            return customerService.getStudentsByFirstOrLastName(q);
        } else {
            return customerService.getCustomers();
        }

    }


    @GetMapping(value = "/events")
    public List<ScheduleEventDto> getAllEvents(@RequestParam(value = "partyId", required = false) Integer partyId) {
        if (partyId == null )
            return eventsService.getAllScheduleEvents();
        else
            return eventsService.getAllEventsByPartyId(partyId);
    }

    @GetMapping(value = "/mechanics")
    public List<MechanicDto> getAllMechanics() {
        return mechanicsService.getAllMechanics();
    }

    @GetMapping(value = "/service-product-types")
    public List<ServiceProductTypeDto> getAllServiceProductTypes() {
        return workshopService.getAllServiceProductTypes();
    }



    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Integer id) {
        Integer instanceId = (id == null || id <=0 ) ? 1 : id;
        return scheduleService.getScheduleInstance(instanceId);
    }




    @PostMapping("/class-rooms")
    public List<ClassRoomDTO> getClassRooms() {
        return premisesService.getClassRooms();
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
    public List<LessonCycleDTO> getAllLessonCycles(@RequestParam(value = "scheduleId") Integer scheduleId) {
        return scheduleService.getAllLessonCycles(scheduleId);
    }

    @PutMapping("/swap-periods-in-schedule")
    public List<LessonCycleDTO> swapPeriodsInSchedule(@RequestBody List<Integer> swapData) {
        if (swapData.size() != 3) throw new IllegalArgumentException("Must receive one schedule ID and two Period IDs.");



        return scheduleService.invertPeriodsInADouble(swapData);
    }

    @GetMapping("/get-build-metric-dto")
    public BuildMetricDto getBuildMetricDto(@RequestParam(value = "scheduleId") Integer scheduleId) {
        return cycleMetricsService.getBuildMetricDto(scheduleId);
    }

    @GetMapping("/get-list-of-schedule-ids")
    public List<Integer> getListOfScheduleIds() {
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

    @GetMapping(value = "/get-lesson-enrollments/{scheduleId}")
    public List<LessonEnrollmentDTO> getLessonEnrollments(@PathVariable Integer scheduleId, @RequestParam Integer studentId) {
        System.out.println("scheduleId: {"+scheduleId + "} \n studentId: {" + studentId + "}");
        return scheduleService.getServiceProductEnrollments(scheduleId, studentId);

    }


}
