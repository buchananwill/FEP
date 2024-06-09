package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.EducationScheduling.Carousel.Matrix.CarouselMatrix;
import com.futuredyme.EducationScheduling.Carousel.Optimisation.CarouselManipulation;
import com.futuredyme.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselOptionRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderRepository;
import com.futuredyme.ServiceLayers.Repositories.UserRoleRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.ServiceCategoryService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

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
    private final ServiceCategoryService serviceCategoryService;
    private final CarouselOrderRepository carouselOrderRepository;
    private final CarouselOptionRepository carouselOptionRepository;
    private final UserRoleRepository userRoleRepository;
    private final PersonGenerator personGenerator;
    private final UserRoleTypeService userRoleTypeService;

    public UserRoleGenerator(CarouselGroupRepository carouselGroupRepository, PersonGenerator personGenerator, ServiceCategoryService serviceCategoryService, CarouselOrderRepository carouselOrderRepository, UserRoleService userRoleService, UserRoleRepository userRoleRepository, UserRoleTypeService userRoleTypeService, SessionFactory sessionFactory, CarouselOptionRepository carouselOptionRepository) {
        this.carouselGroupRepository = carouselGroupRepository;
        this.personGenerator = personGenerator;
        this.serviceCategoryService = serviceCategoryService;
        this.carouselOrderRepository = carouselOrderRepository;
        this.userRoleRepository = userRoleRepository;
        this.userRoleTypeService = userRoleTypeService;
        this.carouselOptionRepository = carouselOptionRepository;
    }

    public List<UserRoleDto> generateUserRolesWithCarouselOrders(String userRoleTypeName, Long serviceCategoryId, int howMany, Map<String, Integer> orderItemFrequencyMap, List<Predicate<CarouselOrder>> orderValidationPredicates, Integer knowledgeLevelOrdinal) {
        List<UserRole> userRoles = generateUserRoles(userRoleTypeName, serviceCategoryId, howMany);
        Optional<CarouselGroup> carouselGroup = carouselGroupRepository.findByKnowledgeLevel_LevelOrdinalAndKnowledgeLevel_ServiceCategory_Id(knowledgeLevelOrdinal, serviceCategoryId);
        if (carouselGroup.isEmpty()) {
            return userRoles.stream().map(UserRole::convertToDto).toList();
        }
        CarouselGroup carouselGroupSafe = carouselGroup.get();
        List<CarouselOrder> carouselOrders = generateCarouselOrders(userRoles, carouselGroupSafe, orderItemFrequencyMap, orderValidationPredicates);
        List<CarouselOrder> carouselOrderListSaved = carouselOrderRepository.saveAllAndFlush(carouselOrders);// The Carousel Orders are saved here.
        HashSet<CarouselOrder> carouselOrdersFromGroup = new HashSet<>(carouselGroupSafe.getCarouselOrders());
        carouselOrdersFromGroup.addAll(carouselOrderListSaved);
        updateCarouselAssignments(carouselGroupSafe, new ArrayList<>(carouselOrdersFromGroup));
            carouselOrderRepository.flush(); // The error is thrown on this line.
        return userRoles.stream().map(UserRole::convertToDto).toList();

    }

    public List<UserRole> generateUserRoles(String userRoleTypeName, Long serviceCategoryId, int howMany) {
        UserRoleType userRoleType = userRoleTypeService.getOrCreateEntity(new UserRoleTypeDto(null, userRoleTypeName));
        ServiceCategory serviceCategory = serviceCategoryService.getEntityById(serviceCategoryId);
        if (serviceCategory == null)
            throw new EntityNotFoundException(String.format("Could not find Service Category named: %s", serviceCategoryId));
        List<UserRole> userRoleList = new ArrayList<>();
        for (int i = 0; i < howMany; i++) {
            userRoleList.add(generateUserRole(userRoleType, serviceCategory));
        }
        return userRoleRepository.saveAll(userRoleList);
    }

    public List<CarouselOrder> generateCarouselOrders(List<UserRole> userRoles, CarouselGroup carouselGroup, Map<String, Integer> orderItemFrequencyMap, List<Predicate<CarouselOrder>> orderValidationPredicates) {
        CarouselOrderGenerator carouselOrderGenerator = new CarouselOrderGenerator(orderItemFrequencyMap, orderValidationPredicates, carouselGroup);
        return userRoles.stream().map(carouselOrderGenerator::generateOrder).toList();
    }

    public UserRole generateUserRole(UserRoleType userRoleType, ServiceCategory serviceCategory) {
        Person person = personGenerator.get();
        return UserRoleService.createUserRole(userRoleType, serviceCategory, person);
    }

    private void updateCarouselAssignments(CarouselGroup carouselGroup, List<CarouselOrder> carouselOrderListSaved) {
        CarouselMatrix<WorkProjectSeriesSchema> workProjectSeriesSchemaCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(carouselOrderListSaved, carouselGroup);
        List<CarouselOption> carouselOptions = carouselGroup.getCarouselOptions();
        for (CarouselOption option : carouselOptions) {
            List<CarouselOrderItem> assignedCarouselOrderItems = new ArrayList<>(option.getAssignedCarouselOrderItems());
            for (CarouselOrderItem coi : assignedCarouselOrderItems) {
                coi.setCarouselOption(null);
            }
            assignedCarouselOrderItems.clear();
            option.getCarousel().getCarouselOptions().remove(option);
            option.getWorkProjectSeriesSchema().getCarouselOptions().remove(option);
        }
        carouselOptionRepository.deleteAll(carouselOptions);
        carouselOptionRepository.flush();
        List<CarouselOption> replacedOptions = ElectiveCarouselOptimisation.assignElectivesToCarousel(workProjectSeriesSchemaCarouselMatrix, carouselOrderListSaved, carouselGroup.getCarousels());
        Set<Long> deletionIdSet = replacedOptions.stream().map(CarouselOption::getId).collect(Collectors.toSet());
//        carouselOptionRepository.deleteAllById(deletionIdSet);
//        carouselOptionRepository.flush();

        List<CarouselOrderItem> orderItemList = carouselOrderListSaved.stream()
                .map(CarouselOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(CarouselOrderItem::isActive)
                .toList();
        List<CarouselOption> carouselOptionList = carouselGroup.getCarouselOptions();
        carouselOptionRepository.saveAll(carouselOptionList);

        Map<CarouselOption, List<CarouselOrderItem>> activeItemsGroupedByCarouselOption = orderItemList.stream().collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOption));

        Map<WorkProjectSeriesSchema, List<CarouselOrderItem>> activeItemsGroupedBySchema = orderItemList.stream().collect(Collectors.groupingBy(CarouselOrderItem::getWorkProjectSeriesSchema));

        CarouselManipulation carouselManipulation = new CarouselManipulation(new ArrayList<>(activeItemsGroupedByCarouselOption.keySet()), orderItemList);

        carouselManipulation.balanceCarousels();
    }



}
