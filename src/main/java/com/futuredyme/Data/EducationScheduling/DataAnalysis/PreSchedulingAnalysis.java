package com.futuredyme.Data.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.NamedNumberRecord;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.SubjectContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase;
import com.futuredyme.Sandbox.JuddFixedCycles;
import org.hibernate.Session;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics.extractStringMapFromYearGroupProductCategory;
import static com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics.getStringIntegerMap;
import static com.futuredyme.Sandbox.CoreTypes.*;
import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class PreSchedulingAnalysis {

    private final CoursePresets coursePresets;
    private CycleFactoryBuilder juddCycleFactoryBuilder;

    public PreSchedulingAnalysis(Session openSession) {
        PersonCache personCache = new PersonCache(openSession);

        // Judd Sandbox Data.
        Cycle juddCycleSchema = openSession.createSelectionQuery("from Cycle", Cycle.class).getSingleResult();
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleSchema);
        this.coursePresets = new JuddCoursePresetsFromDatabase(openSession); // constructor overloading allows specifying a single subject.
        ServiceProductCycleCache cycleRegistry = new ServiceProductCycleCache();
        CycleBoxCache cycleBoxCache = new CycleBoxCache();

        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(coursePresets, juddCycleSchema, cycleRegistry); // TODO handle fixed courses differently to avoid null exceptions when building only a single subject.

        // Generalised Workflow instantiation.
        CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxCache);
        juddBoxBuilder.setPersonRegistryReadOnly(personCache);
        this.juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleSchema, cycleRegistry, coursePresets, juddFixedCycles, cycleBoxCache);
        juddCycleFactoryBuilder.setDefaultConstraintSetting(true);


        Groundworks groundworks = new GroundworksByAcademicLevelOnly(juddBoxBuilder, juddCycleFactoryBuilder);
        Set<Integer> integers = Set.of(7, 8, 9, 10, 11, 12, 13);

        Map<Integer, ServiceProductCategory> integerToAcademicLevelSpgMap = integers.stream().collect(Collectors.toMap(
                Function.identity(),
                integer -> personCache.getAcademicLevelYearGroupMap().keySet().stream().filter(spg -> spg.getName().contains(integer.toString())).findFirst().orElseThrow(IllegalArgumentException::new))
        );

        List<Carousel> electiveChoices13 = ElectiveService.getCarouselsForScheduling(openSession, integerToAcademicLevelSpgMap.get(13));
        List<Carousel> electiveChoices12 = ElectiveService.getCarouselsForScheduling(openSession, integerToAcademicLevelSpgMap.get(12));
        List<Carousel> electiveChoices11 = ElectiveService.getCarouselsForScheduling(openSession, integerToAcademicLevelSpgMap.get(11));
        List<Carousel> electiveChoices10 = ElectiveService.getCarouselsForScheduling(openSession, integerToAcademicLevelSpgMap.get(10));
        List<Carousel> electiveChoices9 = ElectiveService.getCarouselsForScheduling(openSession, integerToAcademicLevelSpgMap.get(9));

        Map<UserPartyRole, List<ServiceProductCycleSchema>> allElectives = new HashMap<>();

        /*
         * Here we can switch on and off different year groups from the allocation process.
         **/
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(13), coursePresets.getYearGroupProductCategory(13), electiveChoices13, 20);
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(12), coursePresets.getYearGroupProductCategory(12), electiveChoices12, 20);
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(11), coursePresets.getYearGroupProductCategory(11), electiveChoices11, 30);
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(10), coursePresets.getYearGroupProductCategory(10), electiveChoices10, 30);
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(9), coursePresets.getYearGroupProductCategory(9), electiveChoices9, 30);
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(8), coursePresets.getYearGroupProductCategory(8), new ArrayList<>(), 30);
        groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(7), coursePresets.getYearGroupProductCategory(7), new ArrayList<>(), 30);

        TaskQueueBuilder taskQueueBuilder = new TaskQueueBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry());


        personCache.getAcademicLevelYearGroupMap().keySet().stream().filter(serviceProductGroup -> integers.contains(getYearGroupInt(serviceProductGroup))).forEach(taskQueueBuilder::addAcademicLevel);

    }

    public AllSubjectsContactTimeDTO getFullSchoolSummary(Session openSession) {

        Set<ServiceProductCategory> allSubjects = coursePresets.getAllSubjects();

        List<SubjectContactTimeDTO> responseList = new ArrayList<>();

        Map<ServiceProductCategory, Integer> serviceProductCategoryIntegerMap = allSubjects.stream().collect(Collectors.toMap(
                Function.identity(),
                subject -> {
                    Set<CycleFactory> factories = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories(subject);
                    Map<CategoryBandwidthToken, Integer> tokenIntegerMap = new HashMap<>();
                    ResourceMetrics.compileBandwidthTokenIntegerMap(factories.stream().toList(), tokenIntegerMap);
                    return ResourceMetrics.getSummedProducts(tokenIntegerMap.entrySet());
                }
        ));

        for (Map.Entry<ServiceProductCategory, Integer> entry : serviceProductCategoryIntegerMap.entrySet()) {
            ServiceProductCategory key = entry.getKey();
            if (!key.getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) {
                int teachers = countProviderRolesForCategory(openSession, key);
                Integer periods = entry.getValue();
                double perTeacher = (double) periods / teachers;
                responseList.add(new SubjectContactTimeDTO(key.getName(), periods, teachers, perTeacher));
            }
        }

        return new AllSubjectsContactTimeDTO(responseList);
    }

    private static int countProviderRolesForCategory(Session openSession, ServiceProductCategory key) {
        return (int) AcademicDataService.getPersonProvidersForCategory(openSession, key).stream().count();
    }

    public NamedNumberRecord getSingleSubjectByYearGroupBreakdown(String serviceProductCategoryName) {
        Map<ServiceProductCategory, List<CycleFactory>> serviceProductGroupListMap = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getServiceProductType().getProductCategory().getName().equalsIgnoreCase(serviceProductCategoryName))
                .collect(Collectors.groupingBy(cycleFactory -> cycleFactory.getCourse().getYearGroupProductCategory()));

        Map<String, Map<CategoryBandwidthToken, Integer>> yearGroupProductCategoryBandwidthTokenIntegerMap = new HashMap<>();
        extractStringMapFromYearGroupProductCategory(serviceProductGroupListMap, yearGroupProductCategoryBandwidthTokenIntegerMap);
        Map<String, Integer> yearGroupNameToTotalContactTimeMap = getStringIntegerMap(yearGroupProductCategoryBandwidthTokenIntegerMap);

        // Name = service product category name, record = year group to contact time total.
        return new NamedNumberRecord(serviceProductCategoryName, yearGroupNameToTotalContactTimeMap);
    }

}
