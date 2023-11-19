package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.ElectivePreferenceDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.StudentDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.YearGroupWithElectivesDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.Query;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ElectiveService {

    private final SessionFactory sessionFactory;

    public ElectiveService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }


    private static List<ElectivePreferenceDTO> getElectivePreferenceDTOList(List<ServiceProductCycleOrder> electiveRankingsFromPartyIds) {
        return electiveRankingsFromPartyIds.stream()
                .flatMap(electiveRanking -> electiveRanking.getElectives().stream().map(ElectivePreferenceDTO::extract))
                .sorted(Comparator
                        .comparing(ElectivePreferenceDTO::userRoleId)
                        .thenComparing(ElectivePreferenceDTO::preferencePosition))
                .toList();
    }

    public YearGroupWithElectivesDTO getYearGroupWithElectives(Integer yearGroupRankInt) {
        YearGroupWithElectivesDTO responseDTO = null;
        Transaction tx = null;

        Session session = sessionFactory.openSession();
        try {
            tx = session.beginTransaction();

            ServiceCategory serviceCategory = AcademicDataService.getServiceCategory(yearGroupRankInt, session);

            Set<ServiceProductType> serviceProductTypeSet = AcademicDataService.getServiceProductTypeSet(session, serviceCategory);

            List<UserPartyRole> yearGroup = StudentService.getYearGroupsByServiceProductTypeSet(session, serviceProductTypeSet);
            List<StudentDTO> studentDTOList = StudentService.getStudentDTOs(yearGroup, session);

            Set<Integer> studentIdList = studentDTOList.stream().map(StudentDTO::id).collect(Collectors.toSet());
            List<ServiceProductCycleOrder> electiveRankingsFromUserRoleIds = getElectiveRankingsFromUserRoleIds(session, studentIdList);

            Set<UUID> serviceProductCycleSchemaUuidSet = getSchemaUuidSet(electiveRankingsFromUserRoleIds);

            RootGraph<ServiceProductCycleSchema> cycleSchemaRootGraph = session.createEntityGraph(ServiceProductCycleSchema.class, "ServiceProductCycleSchemaAndServiceProductType");

            Map<UUID, ServiceProductCycleSchema> idMap = session.createNamedQuery("ServiceProductCycleSchema.findByIdSet", ServiceProductCycleSchema.class)
                    .setEntityGraph(cycleSchemaRootGraph, GraphSemantic.FETCH)
                    .setParameter("idSet", serviceProductCycleSchemaUuidSet)
                    .stream().collect(Collectors.toMap(
                            ServiceProductCycleSchema::getId,
                            schema -> schema
                    ));

            Map<Carousel, List<ServiceProductCycleOrderItem>> orderItemsGroupedByCarousel = groupByCarousel(electiveRankingsFromUserRoleIds);

            List<Carousel> carouselList = getCarousels(session, orderItemsGroupedByCarousel.keySet().stream().map(Carousel::getId).collect(Collectors.toSet()));


            List<ElectiveDTO> electiveDTOs = createElectiveDTOFlatList(idMap, carouselList, orderItemsGroupedByCarousel);
            List<ElectivePreferenceDTO> electivePreferenceDTOList = getElectivePreferenceDTOList(electiveRankingsFromUserRoleIds);
            List<Integer> rowsAndColumns = getRowsAndColumns(carouselList);

            responseDTO = new YearGroupWithElectivesDTO(yearGroupRankInt, rowsAndColumns.get(0), rowsAndColumns.get(1), studentDTOList, electiveDTOs, electivePreferenceDTOList);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (tx != null) session.close();
        } finally {
            session.close();
        }
        return responseDTO;
    }

    private List<ElectiveDTO> createElectiveDTOFlatList(Map<UUID, ServiceProductCycleSchema> idMap, List<Carousel> carouselList, Map<Carousel, List<ServiceProductCycleOrderItem>> orderItemsGroupedByCarousel) {
        Map<Integer, ElectiveDTO> responseMap = new HashMap<>();
        for (Carousel carousel : carouselList) {
            List<ElectiveDTO> intermediateList = new ArrayList<>();
            for (CarouselOption option : carousel.getOptions()) {
                Integer optionId = option.getId();
                UUID courseUuid = option.getServiceProductCycleSchema().getId();
                String courseDescription = ElectiveDTO.getElectiveDescription(idMap.get(courseUuid).getServiceProductType());
                Integer carouselOrdinal = option.getCarousel().getCarouselOrdinal();
                ElectiveDTO nextElectiveDTO = new ElectiveDTO().setId(optionId).setCarouselOrdinal(carouselOrdinal).setUuid(courseUuid.toString()).setName(courseDescription);
                responseMap.put(optionId, nextElectiveDTO);
                intermediateList.add(nextElectiveDTO);
            }
            orderItemsGroupedByCarousel.get(carousel).forEach(serviceProductCycleOrderItem -> {
                Integer id = serviceProductCycleOrderItem.getCarouselOption().getId();
                responseMap.get(id).addSubscriber(serviceProductCycleOrderItem.getElectiveRanking().getServiceUser().getId());
            });
            intermediateList.sort(ElectiveService::sortDtoListBySubscriberNumber);
            for (int i = 0; i < intermediateList.size(); i++) {
                intermediateList.get(i).setElectiveOrdinal(i);
            }
        }

        return responseMap.values().stream().toList();
    }

    private static int sortDtoListBySubscriberNumber(ElectiveDTO electiveDTO, ElectiveDTO electiveDTO1) {
        if (electiveDTO1.equals(electiveDTO)) return 0;
        int subscriberComparison = electiveDTO1.getSubscriberUserRoleIds().size() - electiveDTO.getSubscriberUserRoleIds().size();
        if (subscriberComparison != 0) return subscriberComparison;
        return electiveDTO.getId() - electiveDTO1.getId();
    }

    public static List<ServiceProductCycleOrder> getElectiveRankingsFromUserRoleIds(Session session, Set<Integer> userRoleIdSet) {
        RootGraph<ServiceProductCycleOrder> entityGraph = session.createEntityGraph(ServiceProductCycleOrder.class, "graph.serviceProductCycleOrder");
        Query<ServiceProductCycleOrder> namedQuery = session.createNamedQuery("ServiceProductCycleOrder.findByServiceUserId", ServiceProductCycleOrder.class);
        namedQuery.setParameter("serviceUserIdSet", userRoleIdSet);
        namedQuery.setEntityGraph(entityGraph, GraphSemantic.FETCH);
        List<ServiceProductCycleOrder> resultList = namedQuery.getResultList();
        return resultList;
    }

    @NotNull
    private static Set<UUID> getSchemaUuidSet(List<ServiceProductCycleOrder> electiveRankingsFromUserRoleIds) {
        return electiveRankingsFromUserRoleIds.stream()
                .map(ServiceProductCycleOrder::getElectives)
                .flatMap(List::stream)
                .map(ServiceProductCycleOrderItem::getserviceProductCycleSchema)
                .map(ServiceProductCycleSchema::getId)
                .collect(Collectors.toSet());
    }

    @NotNull
    private static Map<Carousel, List<ServiceProductCycleOrderItem>> groupByCarousel(List<ServiceProductCycleOrder> electiveRankingsFromUserRoleIds) {
        return electiveRankingsFromUserRoleIds.stream().map(ServiceProductCycleOrder::getElectives)
                .flatMap(List::stream)
                .filter(ServiceProductCycleOrderItem::isActive)
                .collect(Collectors.groupingBy(ServiceProductCycleOrderItem::getAssignedCarousel));
    }

    private static List<Carousel> getCarousels(Session session, Set<UUID> carouselIdSet) {
        RootGraph<Carousel> entityGraph = session.createEntityGraph(Carousel.class, "graph.carouselWithAssociatedOptions");
        List<Carousel> carouselList = session.createNamedQuery("Carousel.findByIdSetOrderByCarouselOrdinalAsc", Carousel.class)
                .setParameter("idSet", carouselIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();

        return carouselList;


    }

    private List<Integer> getRowsAndColumns(List<Carousel> carouselList) {
        Integer rows = carouselList.stream().map(Carousel::getOptions).max(Comparator.comparing(Set::size)).map(Set::size).orElse(0);
        int columns = carouselList.isEmpty() ? 0 : carouselList.size();
        return List.of(rows, columns);
    }

    public Map<Integer, List<ElectivePreferenceDTO>> putCarouselAssignments(Map<Integer, List<ElectivePreferenceDTO>> updatedCarouselAssignments) {

                sessionFactory.inTransaction(session -> {
                            Set<ServiceProductCycleOrder> updatedRankings = new HashSet<>();

                            List<ServiceProductCycleOrder> electiveRankingsFromPartyIds = getElectiveRankingsFromUserRoleIds(session, updatedCarouselAssignments.keySet());

                            // Order Items have a composite key so we need a nested map of service user ID, then schema UUID.
                            Map<Integer, Map<UUID, ServiceProductCycleOrderItem>> userIdToUuidToCycleOrderMap = electiveRankingsFromPartyIds.stream().collect(Collectors.toMap(
                                    serviceProductCycleOrder -> serviceProductCycleOrder.getServiceUser().getId(),
                                    electiveRanking -> electiveRanking.getElectives().stream().collect(Collectors.toMap(
                                            spcoi -> spcoi.getserviceProductCycleSchema().getId(),
                                            Function.identity()
                                    ))
                            ));
                            Set<Integer> carouselOptionIdSet = updatedCarouselAssignments.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::assignedCarouselOptionId).collect(Collectors.toSet());

                            Map<Integer, CarouselOption> idMap = session.createNamedQuery("CarouselOption.findByIdSet", CarouselOption.class)
                                    .setParameter("idSet", carouselOptionIdSet)
                                    .stream().collect(Collectors.toMap(
                                            CarouselOption::getId,
                                            carouselOption -> carouselOption
                                    ));

                            Set<UUID> orderItemIds = updatedCarouselAssignments.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::uuid).map(UUID::fromString).collect(Collectors.toSet());



                            boolean addThisRanking = false;
                            updatedCarouselAssignments.forEach((id, list) ->{
                                for (ElectivePreferenceDTO preferenceOrderItem : list) {

                                UUID uuid = UUID.fromString(preferenceOrderItem.uuid());

                                Integer userRoleId = preferenceOrderItem.userRoleId();
                                Map<UUID, ServiceProductCycleOrderItem> uuidServiceProductCycleOrderItemMap = userIdToUuidToCycleOrderMap.get(userRoleId);
                                ServiceProductCycleOrderItem serviceProductCycleOrderItem = uuidServiceProductCycleOrderItemMap.get(uuid);
                                boolean updatePreferenceActive = serviceProductCycleOrderItem.isActive() != preferenceOrderItem.isActive();
                                Integer carouselOptionId = !serviceProductCycleOrderItem.hasAssignedCarousel() ? -1 : serviceProductCycleOrderItem.getCarouselOption().getId();
                                boolean updateAssignedCarouselOption = !carouselOptionId.equals(preferenceOrderItem.assignedCarouselOptionId());
                                if (updatePreferenceActive || updateAssignedCarouselOption) {
                                    serviceProductCycleOrderItem.setActive(preferenceOrderItem.isActive());
                                    serviceProductCycleOrderItem.setCarouselOption(idMap.get(preferenceOrderItem.assignedCarouselOptionId()));
                                    updatedRankings.add(serviceProductCycleOrderItem.getElectiveRanking());
                                }
                                }
                            });



            updatedRankings.forEach(session::persist);
            session.flush();
        });
        return updatedCarouselAssignments;
    }

}
