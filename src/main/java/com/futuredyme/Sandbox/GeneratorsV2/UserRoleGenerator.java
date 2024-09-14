package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderRepository;
import com.futuredyme.ServiceLayers.Repositories.UserRoleRepository;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Predicate;

@Component
public class UserRoleGenerator {

    /*
    1. Retrieve the "student" user role type
    2. Generate a person.
    3. Assign them a student role.
    4? Associate them with a year group
    5? Generate carousel order as per their year groups available options?

    * */


    private final CarouselGroupRepository carouselGroupRepository;
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;
    private final CarouselOrderRepository carouselOrderRepository;

    private final CarouselOrderService carouselOrderService;
    private final CarouselOptionRepository carouselOptionRepository;
    private final UserRoleRepository userRoleRepository;
    private final PersonGenerator personGenerator;
    private final UserRoleTypeService userRoleTypeService;

    public UserRoleGenerator(CarouselGroupRepository carouselGroupRepository, PersonGenerator personGenerator, KnowledgeLevelSeriesService knowledgeLevelSeriesService, CarouselOrderRepository carouselOrderRepository, UserRoleService userRoleService, UserRoleRepository userRoleRepository, UserRoleTypeService userRoleTypeService, SessionFactory sessionFactory, CarouselOrderService carouselOrderService, CarouselOptionRepository carouselOptionRepository) {
        this.carouselGroupRepository = carouselGroupRepository;
        this.personGenerator = personGenerator;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.carouselOrderRepository = carouselOrderRepository;
        this.userRoleRepository = userRoleRepository;
        this.userRoleTypeService = userRoleTypeService;
        this.carouselOrderService = carouselOrderService;
        this.carouselOptionRepository = carouselOptionRepository;
    }

    public List<UserRoleDto> generateUserRolesWithCarouselOrders(String userRoleTypeName, Long knowledgeLevelSeries, int howMany, Map<String, Integer> orderItemFrequencyMap, List<Predicate<CarouselOrder>> orderValidationPredicates, Integer knowledgeLevelOrdinal) {
        List<UserRole> userRoles = generateUserRoles(userRoleTypeName, knowledgeLevelSeries, howMany);
        Optional<CarouselGroup> carouselGroup = carouselGroupRepository.findByKnowledgeLevel_LevelOrdinalAndKnowledgeLevel_KnowledgeLevelSeries_Id(knowledgeLevelOrdinal, knowledgeLevelSeries);
        if (carouselGroup.isEmpty()) {
            return userRoles.stream().map(UserRole::convertToDto).toList();
        }
        CarouselGroup carouselGroupSafe = carouselGroup.get();
        List<CarouselOrder> carouselOrders = generateCarouselOrders(userRoles, carouselGroupSafe, orderItemFrequencyMap, orderValidationPredicates);
        List<CarouselOrder> carouselOrderListSaved = carouselOrderRepository.saveAllAndFlush(carouselOrders);// The Carousel Orders are saved here.
        HashSet<CarouselOrder> carouselOrdersFromGroup = new HashSet<>(carouselGroupSafe.getCarouselOrders());
        carouselOrdersFromGroup.addAll(carouselOrderListSaved);
        carouselOrderService.resetCarouselAssignments(carouselGroupSafe, new ArrayList<>(carouselOrdersFromGroup));
            carouselOrderRepository.flush(); // The error is thrown on this line.
        return userRoles.stream().map(UserRole::convertToDto).toList();

    }

    public List<UserRole> generateUserRoles(String userRoleTypeName, Long knowledgeLevelSeriesId, int howMany) {
        UserRoleType userRoleType = userRoleTypeService.getOrCreateEntity(new UserRoleTypeDto(null, userRoleTypeName));
        KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevelSeriesService.getEntityById(knowledgeLevelSeriesId);
        if (knowledgeLevelSeries == null)
            throw new EntityNotFoundException(String.format("Could not find Service Category named: %s", knowledgeLevelSeriesId));
        List<UserRole> userRoleList = new ArrayList<>();
        for (int i = 0; i < howMany; i++) {
            userRoleList.add(generateUserRole(userRoleType, knowledgeLevelSeries));
        }
        return userRoleRepository.saveAll(userRoleList);
    }

    public List<CarouselOrder> generateCarouselOrders(List<UserRole> userRoles, CarouselGroup carouselGroup, Map<String, Integer> orderItemFrequencyMap, List<Predicate<CarouselOrder>> orderValidationPredicates) {
        CarouselOrderGenerator carouselOrderGenerator = new CarouselOrderGenerator(orderItemFrequencyMap, orderValidationPredicates, carouselGroup);
        return userRoles.stream().map(carouselOrderGenerator::generateOrder).toList();
    }

    public UserRole generateUserRole(UserRoleType userRoleType, KnowledgeLevelSeries knowledgeLevelSeries) {
        Person person = personGenerator.get();
        return UserRoleService.createUserRole(userRoleType, knowledgeLevelSeries, person);
    }




}
