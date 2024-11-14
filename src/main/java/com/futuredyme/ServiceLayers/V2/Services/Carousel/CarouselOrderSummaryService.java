package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.CarouselOrderSummaryDto;
import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderRepository;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import com.futuredyme.ServiceLayers.Repositories.UserRoleRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CarouselOrderSummaryService {

    public static final String KEYS = "keys";
    public static final String ENTITY_IDS = "entityIds";
    private static final Logger log = LoggerFactory.getLogger(CarouselOrderSummaryService.class);
    private final CarouselOrderRepository carouselOrderRepository;
    private final UserRoleRepository userRoleRepository;

    private final CarouselGroupRepository carouselGroupRepository;
    private final PersonRepository personRepository;
    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    public CarouselOrderSummaryService(CarouselOrderRepository carouselOrderRepository, UserRoleRepository userRoleRepository, CarouselGroupRepository carouselGroupRepository,
                                       PersonRepository personRepository, WorkProjectSeriesSchemaService workProjectSeriesSchemaService) {
        this.carouselOrderRepository = carouselOrderRepository;
        this.userRoleRepository = userRoleRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.personRepository = personRepository;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
    }


    @Transactional
    public List<CarouselOrderDto> postCarouselOrdersForNewUsers(String carouselGroupName, List<CarouselOrderSummaryDto> carouselOrderSummaryDtoList) {
        CarouselGroup carouselGroup = carouselGroupRepository.findByName(carouselGroupName);
        if (carouselGroup == null) {
            log.warn("CarouselGroup does not exist with name: {}", carouselGroupName);
            return new ArrayList<>();
        }
        List<Person> list = carouselOrderSummaryDtoList.stream().map(dto -> new Person(new PersonDto(null, dto.getDateOfBirth(), dto.getFName(), dto.getLName()))).toList();
        List<Person> people = personRepository.saveAllAndFlush(list);
        List<UserRole> userRoles = userRoleRepository.saveAllAndFlush(people.stream().map(UserRole::new).toList());
        Map<String, UserRole> stringUserRoleMap = userRoles.stream().collect(Collectors.toMap(
                ur -> ur.getParty().getNameDateOfBirthString(),
                Function.identity()
        ));
        Map<String, CarouselOrderSummaryDto> stringOrderMap = carouselOrderSummaryDtoList.stream().collect(Collectors.toMap(
                CarouselOrderSummaryDto::getPersonString,
                Function.identity()
        ));
        Map<UserRole, CarouselOrderSummaryDto> userRoleCarouselOrderSummaryDtoMap = MappingFunctions.joinMapsOnCommonKey(stringUserRoleMap, stringOrderMap);
        List<CarouselOrder> carouselOrders = carouselOrderRepository.saveAllAndFlush(userRoleCarouselOrderSummaryDtoMap.keySet().stream().map(carouselGroup::addOrder).toList());
        Set<WorkProjectSeriesSchemaSummaryId> collect = carouselOrderSummaryDtoList.stream().map(CarouselOrderSummaryDto::getOrderItemWpssSummaryIdList)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        Map<WorkProjectSeriesSchemaSummaryId, WorkProjectSeriesSchema> summaryIdToWpssMap = workProjectSeriesSchemaService.getSummaryIdToWpssMap(collect);

        int size = carouselGroup.getCarousels().size();

        for (CarouselOrder carouselOrder : carouselOrders) {
            CarouselOrderSummaryDto carouselOrderSummaryDto = userRoleCarouselOrderSummaryDtoMap.get(carouselOrder.getUserRole());
            for (WorkProjectSeriesSchemaSummaryId workProjectSeriesSchemaSummaryId : carouselOrderSummaryDto.getOrderItemWpssSummaryIdList()) {
                WorkProjectSeriesSchema workProjectSeriesSchema = summaryIdToWpssMap.get(workProjectSeriesSchemaSummaryId);
                CarouselOrderItem carouselOrderItem = carouselOrder.addItem(workProjectSeriesSchema);
                if (carouselOrderItem.getPreferencePosition() > size) carouselOrderItem.setActive(false);
            }
        }
        carouselOrderRepository.flush();
        return (carouselOrders.stream().map(CarouselOrder::convertToDto).toList());

    }


}
