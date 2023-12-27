package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.CarouselGroupDto;
import com.futuredyme.GenericData.CarouselScheduling.*;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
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

    public YearGroupWithElectivesDTO getYearGroupWithElectives(String carouselGroupId) {
        YearGroupWithElectivesDTO responseDTO = null;
        Transaction tx = null;

        Session session = sessionFactory.openSession();
        try {
            tx = session.beginTransaction();

            List<CarouselOrderItem> carouselOrderItemsByCarouselGroupId = HibernateQuery.findCarouselOrderItemsByCarouselGroupId(session, carouselGroupId);

            Set<Integer> userPartyRoleIds = carouselOrderItemsByCarouselGroupId.stream().map(CarouselOrderItem::getCarouselOrder).map(CarouselOrder::getUserPartyRole).map(UserPartyRole::getId).collect(Collectors.toSet());

//            KnowledgeLevel knowledgeLevel = AcademicDataService.getKnowledgeLevel(carouselGroupId, session);

//            List<UserPartyRole> userPartyRoles = StudentService.getUserPartyRolesByKnowledgeLevel(session, knowledgeLevel).stream().filter(role -> role.getName().equals(PartyTypes.STUDENT_USER_ROLE_NAME)).toList();
            ;
            List<UserPartyRole> userPartyRoles = HibernateQuery.findUserPartyRolesByIdSet(session, userPartyRoleIds);

            List<StudentDTO> studentDTOList = StudentService.getStudentDTOs(userPartyRoles, session);

//            Set<Integer> studentIdList = studentDTOList.stream().map(StudentDTO::id).collect(Collectors.toSet());
            List<CarouselOrderItem> electiveRankingsFromUserRoleIds = HibernateQuery.findServiceProductOrderItemsFromUserRoleIds(session, userPartyRoleIds);

            Set<UUID> serviceProductCycleSchemaUuidSet = getSchemaUuidSet(electiveRankingsFromUserRoleIds);

            RootGraph<ServiceProductCycleSchema> cycleSchemaRootGraph = session.createEntityGraph(ServiceProductCycleSchema.class, "ServiceProductCycleSchemaAndServiceProductType");

            Map<UUID, ServiceProductCycleSchema> idMap = session.createNamedQuery("ServiceProductCycleSchema.findByIdSet", ServiceProductCycleSchema.class)
                    .setEntityGraph(cycleSchemaRootGraph, GraphSemantic.FETCH)
                    .setParameter("idSet", serviceProductCycleSchemaUuidSet)
                    .stream().collect(Collectors.toMap(
                            ServiceProductCycleSchema::getId,
                            schema -> schema
                    ));

            Map<Carousel, List<CarouselOrderItem>> orderItemsGroupedByCarousel = groupByCarousel(electiveRankingsFromUserRoleIds);

            List<Carousel> carouselList = getCarousels(session, orderItemsGroupedByCarousel.keySet().stream().map(Carousel::getId).collect(Collectors.toSet()));

            String carouselGroupName = carouselList.stream().map(Carousel::getCarouselGroup).findFirst().map(CarouselGroup::getName).orElse("No Name");

            List<ElectiveDTO> electiveDTOs = createElectiveDTOFlatList(idMap, carouselList, orderItemsGroupedByCarousel);
            List<ElectivePreferenceDTO> electivePreferenceDTOList = getElectivePreferenceDTOList(electiveRankingsFromUserRoleIds);
            List<Integer> rowsAndColumns = getRowsAndColumns(carouselList);

            responseDTO = new YearGroupWithElectivesDTO(carouselGroupName, carouselGroupId, rowsAndColumns.get(0), rowsAndColumns.get(1), studentDTOList, electiveDTOs, electivePreferenceDTOList);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (tx != null) session.close();
        } finally {
            session.close();
        }
        return responseDTO;
    }

    @NotNull
    private static Set<UUID> getSchemaUuidSet(List<CarouselOrderItem> electiveRankingsFromUserRoleIds) {
        return electiveRankingsFromUserRoleIds.stream()
                .map(CarouselOrderItem::getserviceProductCycleSchema)
                .map(ServiceProductCycleSchema::getId)
                .collect(Collectors.toSet());
    }

    @NotNull
    private static Map<Carousel, List<CarouselOrderItem>> groupByCarousel(List<CarouselOrderItem> carouselOrderItems) {
        return carouselOrderItems.stream()
                .filter(CarouselOrderItem::isActive)
                .collect(Collectors.groupingBy(CarouselOrderItem::getAssignedCarousel));
    }

    private static List<Carousel> getCarousels(Session session, Set<UUID> carouselIdSet) {
        RootGraph<Carousel> entityGraph = session.createEntityGraph(Carousel.class, "graph.carouselWithAssociatedOptions");
        List<Carousel> carouselList = session.createNamedQuery("Carousel.findByIdSetOrderByCarouselOrdinalAsc", Carousel.class)
                .setParameter("idSet", carouselIdSet)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .getResultList();

        return carouselList;


    }

    private List<ElectiveDTO> createElectiveDTOFlatList(Map<UUID, ServiceProductCycleSchema> idMap, List<Carousel> carouselList, Map<Carousel, List<CarouselOrderItem>> orderItemsGroupedByCarousel) {
        Map<Integer, ElectiveDTO> responseMap = new HashMap<>();
        for (Carousel carousel : carouselList) {
            List<ElectiveDTO> intermediateList = new ArrayList<>();
            for (CarouselOption option : carousel.getOptions()) {
                Integer optionId = option.getId();
                UUID courseUuid = option.getServiceProductCycleSchema().getId();
                String courseDescription = ElectiveDTO.getSubjectDescription(idMap.get(courseUuid).getServiceProductType());
                Integer carouselOrdinal = option.getCarousel().getCarouselOrdinal();
                ElectiveDTO nextElectiveDTO = new ElectiveDTO().setId(optionId).setCarouselOrdinal(carouselOrdinal).setCourseId(courseUuid.toString()).setName(courseDescription);
                responseMap.put(optionId, nextElectiveDTO);
                intermediateList.add(nextElectiveDTO);
            }
            orderItemsGroupedByCarousel.get(carousel).forEach(serviceProductCycleOrderItem -> {
                Integer id = serviceProductCycleOrderItem.getCarouselOption().getId();
                responseMap.get(id).addSubscriber(serviceProductCycleOrderItem.getCarouselOrder().getUserPartyRole().getId());
            });
            intermediateList.sort(ElectiveService::sortDtoListBySubscriberNumber);
            for (int i = 0; i < intermediateList.size(); i++) {
                intermediateList.get(i).setElectiveOrdinal(i);
            }
        }

        return responseMap.values().stream().toList();
    }

    private static List<ElectivePreferenceDTO> getElectivePreferenceDTOList(List<CarouselOrderItem> carouselOrderItems) {
        return carouselOrderItems.stream()
                .map(ElectivePreferenceDTO::extract)
                .sorted(Comparator
                        .comparing(ElectivePreferenceDTO::getUserRoleId)
                        .thenComparing(ElectivePreferenceDTO::getPreferencePosition))
                .toList();
    }

    private List<Integer> getRowsAndColumns(List<Carousel> carouselList) {
        Integer rows = carouselList.stream().map(Carousel::getOptions).max(Comparator.comparing(Set::size)).map(Set::size).orElse(0);
        int columns = carouselList.isEmpty() ? 0 : carouselList.size();
        return List.of(rows, columns);
    }

    private static int sortDtoListBySubscriberNumber(ElectiveDTO electiveDTO, ElectiveDTO electiveDTO1) {
        if (electiveDTO1.equals(electiveDTO)) return 0;
        int subscriberComparison = electiveDTO1.getSubscriberUserRoleIds().size() - electiveDTO.getSubscriberUserRoleIds().size();
        if (subscriberComparison != 0) return subscriberComparison;
        return electiveDTO.getId() - electiveDTO1.getId();
    }

    public List<ElectivePreferenceDTO> putCarouselAssignments(List<ElectivePreferenceDTO> updatedCarouselAssignmentList) {
        Map<Integer, List<ElectivePreferenceDTO>> updatedCarouselAssignmentMap = updatedCarouselAssignmentList.stream().collect(Collectors.groupingBy(ElectivePreferenceDTO::getUserRoleId));
    List<ElectivePreferenceDTO> responseList = new ArrayList<>();

        sessionFactory.inTransaction(session -> {
            Set<CarouselOrder> updatedRankings = new HashSet<>();

            List<CarouselOrder> electiveRankingsFromPartyIds = HibernateQuery.findServiceProductOrdersFromUserRoleIds(session, updatedCarouselAssignmentMap.keySet());

            // Order Items have a composite key so we need a nested map of service user ID, then schema UUID.
            Map<Integer, Map<Integer, CarouselOrderItem>> userRoleIdPreferencePositionMap = electiveRankingsFromPartyIds.stream().collect(Collectors.toMap(
                    serviceProductCycleOrder -> serviceProductCycleOrder.getUserPartyRole().getId(),
                    electiveRanking -> electiveRanking.getOrderItems().stream().collect(Collectors.toMap(
                            CarouselOrderItem::getPreferencePosition,
                            Function.identity()
                    ))
            ));
            Set<Integer> carouselOptionIdSet = updatedCarouselAssignmentMap.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::getAssignedCarouselOptionId).collect(Collectors.toSet());

            List<CarouselOption> carouselOptionList = HibernateQuery.findCarouselOptionsByIdSet(session, carouselOptionIdSet);
            Map<Integer, CarouselOption> idMap = carouselOptionList.stream().collect(Collectors.toMap(
                            CarouselOption::getId,
                            carouselOption -> carouselOption
                    ));

            Set<UUID> orderItemIds = updatedCarouselAssignmentMap.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::getCourseId).map(UUID::fromString).collect(Collectors.toSet());


            boolean addThisRanking = false;
            for (ElectivePreferenceDTO electivePreferenceDTO : updatedCarouselAssignmentList) {
                Integer userRoleId = electivePreferenceDTO.getUserRoleId();
                Integer preferencePosition = electivePreferenceDTO.getPreferencePosition();
                Map<Integer, CarouselOrderItem> integerServiceProductCycleOrderItemMap = userRoleIdPreferencePositionMap.get(userRoleId);
                if (integerServiceProductCycleOrderItemMap == null ) continue;
                CarouselOrderItem carouselOrderItem = integerServiceProductCycleOrderItemMap.get(preferencePosition);
                if (carouselOrderItem == null) continue;
                carouselOrderItem.setActive(electivePreferenceDTO.isActive());
                carouselOrderItem.setCarouselOption(idMap.get(electivePreferenceDTO.getAssignedCarouselOptionId()));
                updatedRankings.add(carouselOrderItem.getCarouselOrder());
                responseList.add(electivePreferenceDTO);
            }


            updatedRankings.forEach(session::persist);
            session.flush();

        });
        return responseList;
    }

    public List<ElectivePreferenceDTO> rotationCarouselOptionEnrollments(OptionRotationDTO optionRotationDTO) {
        List<Integer> carouselOptionIdList = optionRotationDTO.carouselOptionIdList();
        Integer rotationDirection = optionRotationDTO.rotationDirection();
        List<Integer> studentIdList = optionRotationDTO.studentIdList();
        List<ElectivePreferenceDTO> updatedEnrollmentsList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<CarouselOption> carouselOptionsByIdSet = HibernateQuery.findCarouselOptionsByIdSet(session, new HashSet<>(carouselOptionIdList));
            Map<Integer, CarouselOption> carouselOrdinalTorCarouselOptionMap = carouselOptionsByIdSet.stream().collect(Collectors.toMap(
                    carouselOption -> carouselOption.getCarousel().getCarouselOrdinal(),
                    carouselOption -> carouselOption
            ));
            List<Integer> orderedOrdinalList = carouselOrdinalTorCarouselOptionMap.keySet().stream().sorted(Comparator.naturalOrder()).toList();
            Map<Integer, List<CarouselOrderItem>> studentIdToOrderItemList = HibernateQuery.findServiceProductOrderItemsFromUserRoleIds(session, new HashSet<>(studentIdList)).stream().collect(Collectors.groupingBy(spcoi -> spcoi.getCarouselOrder().getUserPartyRole().getId()));
            Set<UUID> carouselIdSet = carouselOptionsByIdSet.stream().map(CarouselOption::getCarousel).map(Carousel::getId).collect(Collectors.toSet());
            List<CarouselOption> carouselOptionsByCarouselIdSet = HibernateQuery.findCarouselOptionsByCarouselIdSet(session, carouselIdSet);
            Map<UUID, List<CarouselOption>> carouselIdToOptionListMap = carouselOptionsByCarouselIdSet.stream().collect(Collectors.groupingBy(carouselOption -> carouselOption.getCarousel().getId()));
            Integer first = carouselOrdinalTorCarouselOptionMap.keySet().stream().min(Comparator.naturalOrder()).orElse(-1);
            Integer last = carouselOrdinalTorCarouselOptionMap.keySet().stream().max(Comparator.naturalOrder()).orElse(-1);
            if (first.equals(last)) throw new IllegalStateException("Cannot rotate on single option, or no options received.");
            Function<CarouselOption, UUID> carouselIdMapper = (CarouselOption carouselOption) -> {
                int updatedOrdinal;
                Integer carouselOrdinal = carouselOption.getCarousel().getCarouselOrdinal();
                if (rotationDirection > 0 && carouselOrdinal.equals(last)) {
                    updatedOrdinal = first;
                } else if (rotationDirection < 0 && carouselOrdinal.equals(first)) {
                    updatedOrdinal = last;
                } else {
                    int currentIndex = orderedOrdinalList.indexOf(carouselOrdinal);
                    updatedOrdinal = orderedOrdinalList.get(currentIndex + rotationDirection);
                };
                return carouselOrdinalTorCarouselOptionMap.get(updatedOrdinal).getCarousel().getId();
            };
            Function<CarouselOption, CarouselOption> carouselOptionMapper = (CarouselOption carouselOption) -> {
                UUID carouselId = carouselIdMapper.apply(carouselOption);
                UUID schemaId = carouselOption.getServiceProductCycleSchema().getId();
                return carouselIdToOptionListMap.get(carouselId).stream().filter(carOp -> carOp.getServiceProductCycleSchema().getId().equals(schemaId)).findAny().orElseThrow();
            };
            List<CarouselOrderItem> updatedOrderItemList = new ArrayList<>();
            for (CarouselOption carouselOption : carouselOptionsByIdSet) {
                Integer carouselOptionId = carouselOption.getId();
                CarouselOption updatedCarouselOption = carouselOptionMapper.apply(carouselOption);
                for (Integer studentId : studentIdList) {
                    CarouselOrderItem carouselOrderItem = studentIdToOrderItemList.get(studentId).stream().filter(CarouselOrderItem::isActive).filter(item -> item.getCarouselOption().getId().equals(carouselOptionId)).findFirst().orElseThrow();
                    carouselOrderItem.setCarouselOption(updatedCarouselOption);
                    updatedOrderItemList.add(carouselOrderItem);
                }
            }
            updatedOrderItemList.stream().map(ElectivePreferenceDTO::extract).forEach(updatedEnrollmentsList::add);
            session.flush();
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }
    return updatedEnrollmentsList;
    }

    public List<CarouselGroupDto> getCarouselGroupList() {
        List<CarouselGroupDto> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            List<CarouselGroup> allCarouselGroups = HibernateQuery.findAllCarouselGroups(session);
            allCarouselGroups.stream().map(carouselGroup -> new CarouselGroupDto(carouselGroup.getId(), carouselGroup.getName())).forEach(responseList::add);
        }
        return responseList;
    }
}
