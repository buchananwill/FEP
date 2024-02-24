package com.futuredyme.ServiceLayers.WorkshopScheduling;

import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services.*;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ProductComponentStateDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.AssetDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.WorkTaskDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.*;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound.*;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/workshop")
@Profile("update-workshop")
public class RestController {


    private final WorkshopService workshopService;

    private final GraphService graphService;
    private final CustomerService customerService;
    private final ScheduleService scheduleService;
    private final MechanicsService mechanicsService;
    private final EventsService eventsService;
    private final AuthenticationService authenticationService;
    private final PremisesService premisesService;
    private final AcademicDataService academicDataService;
    private final CycleMetricsService cycleMetricsService;

    public RestController(CustomerService customerService, ScheduleService scheduleService, ElectiveService electiveService, WorkshopService workshopService, GraphService graphService, MechanicsService mechanicsService, EventsService eventsService, AuthenticationService authenticationService, PremisesService premisesService, AcademicDataService academicDataService, CycleMetricsService cycleMetricsService) {
        this.customerService = customerService;
        this.scheduleService = scheduleService;
        this.workshopService = workshopService;
        this.graphService = graphService;
        this.mechanicsService = mechanicsService;
        this.eventsService = eventsService;

        this.authenticationService = authenticationService;
        this.premisesService = premisesService;
        this.academicDataService = academicDataService;
        this.cycleMetricsService = cycleMetricsService;
    }

    @GetMapping(value = "/asset-graph/{nodeId}")
    public GraphDto<AssetDto> getAssetDtoGraph(@PathVariable Long nodeId, @RequestParam Integer maxDepth){
        Integer depthForQuery = maxDepth != null ? maxDepth : 1;
        return graphService.getAssetGraph(nodeId, depthForQuery);
    }
    @GetMapping(value = "/product-component-graph/{productId}")
    public GraphDto<ProductComponentDto> getProductComponentGraph(@PathVariable Long productId, @RequestParam Integer maxDepth){
        Integer depthForQuery = maxDepth != null ? maxDepth : 1;
        return graphService.getProductComponentGraph(productId, depthForQuery);
    }

        @GetMapping(value = "/product-component-state-graph/{productId}")
    public GraphDto<ProductComponentStateDto> getProductComponentStateGraph(@PathVariable Long productId, @RequestParam Integer maxDepth){
        Integer depthForQuery = maxDepth != null ? maxDepth : 1;
        return graphService.getProductComponentStateGraph(productId, depthForQuery);
    }



    @GetMapping(value = "/customers", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserRoleDto> getCustomers(@RequestParam(value = "q", required = false) String q) {
        System.out.println("Param: " + q);
        if (q != null && !q.isEmpty()) {
            return customerService.getStudentsByFirstOrLastName(q);
        } else {
            return customerService.getCustomers();
        }

    }

    @GetMapping(value = "/customers/{id}")
    public UserRoleDto getCustomer(@PathVariable Integer id) {
        return customerService.getCustomerById(id);
    }

    @GetMapping(value = "/customers/{id}/workshop_tasks")
    public List<WorkTaskDto> getWorkshopTasks(@PathVariable Integer id){
        return customerService.getWorkshopTasks(id);
    }

    @GetMapping(value = "/workshop_tasks/{id}")
    public WorkTaskDto getWorkshopTask(@PathVariable Long id) {
        return customerService.getWorkshopTask(id);
    }
    @PatchMapping(value = "/workshop_tasks")
    public WorkTaskDto getWorkshopTask(@RequestBody WorkTaskDto worKTaskDto) {
        return customerService.patchWorkshopTask(worKTaskDto);
    }


    @GetMapping(value = "/events")
    public List<EventDto> getAllEvents(@RequestParam(value = "partyId", required = false) Integer partyId) {
        if (partyId == null )
            return eventsService.getAllScheduleEvents();
        else
            return eventsService.getAllEventsByPartyId(partyId);
    }

    @PatchMapping(value = "/events")
    public EventDto patchEvent(@RequestBody EventDto event) {
        return eventsService.patchEvent(event);
    }

    @GetMapping(value = "/mechanics")
    public List<ProviderRoleDto> getAllMechanics() {
        return mechanicsService.getAllMechanics();
    }

    @GetMapping(value = "/mechanics/{mechanicId}/availability")
    public List<ProviderAvailabilityDto> getProviderAvailability(@PathVariable Integer mechanicId) {
        return mechanicsService.getProviderAvailability(mechanicId);
    }

    @GetMapping(value = "/cycleSubspans")
    public CycleDto getAllCycleSubspans() {
        return workshopService.getAllCycleSubspans(1);
    }

    @GetMapping(value = "/service-product-types")
    public List<WorkTaskTypeDto> getAllServiceProductTypes() {
        return workshopService.getAllServiceProductTypes();
    }

    @PutMapping(value = "/mechanics/availabilities")
    public List<ProviderAvailabilityDto> putProviderAvailabilities(@RequestBody List<ProviderAvailabilityDto> providerAvailabilityDtoList) {
        return mechanicsService.putProviderAvailabilities(providerAvailabilityDtoList);
    }

    @PatchMapping(value = "/mechanics")
    public List<ProviderRoleDto> putProviderRoles(@RequestBody List<ProviderRoleDto> providerRoleDtos) {
        return mechanicsService.patchProviderRoles(providerRoleDtos);
    }

    @PostMapping(value = "/mechanics")
    public ProviderRoleDto createMechanic(@RequestBody NewProviderRoleDto providerRoleDto) {
        return mechanicsService.createMechanic(providerRoleDto);
    }



    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Integer id) {
        Integer instanceId = (id == null || id <=0 ) ? 1 : id;
        return scheduleService.getScheduleInstance(instanceId);
    }




    @GetMapping("/class-rooms")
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
