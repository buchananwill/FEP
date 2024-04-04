package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.EducationScheduling.Carousel.Matrix.CarouselElement;
import com.futuredyme.EducationScheduling.Carousel.Matrix.GraphAffinityCarouselMatrix;
import com.futuredyme.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;

import com.futuredyme.Entities.CarouselScheduling.*;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Bespoke.*;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderItemRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ElectiveService {

    private final SessionFactory sessionFactory;

    private final CarouselOrderItemRepository carouselOrderItemRepository;



    public ElectiveService(SessionFactory sessionFactory, CarouselOrderItemRepository carouselOrderItemRepository) {
        this.sessionFactory = sessionFactory;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
    }

    public YearGroupWithElectivesDTO getYearGroupWithElectives(String carouselGroupId) {
        YearGroupWithElectivesDTO responseDTO = null;
        Transaction tx = null;

        Session session = sessionFactory.openSession();
        try {
            tx = session.beginTransaction();

            List<CarouselOrderItem> carouselOrderItemsByCarouselGroupId = Find.findCarouselOrderItemsByCarouselGroupId(session, carouselGroupId);

            Set<Long> userPartyRoleIds = carouselOrderItemsByCarouselGroupId.stream().map(CarouselOrderItem::getCarouselOrder).map(CarouselOrder::getUserPartyRole).map(UserRole::getId).collect(Collectors.toSet());
         ;
            List<UserRole> userRoles = Find.findUserPartyRolesByIdSet(session, userPartyRoleIds);


            List<CarouselOrderItem> electiveRankingsFromUserRoleIds = Find.findServiceProductOrderItemsFromUserRoleIds(session, userPartyRoleIds);

            Map<UUID, WorkProjectSeriesSchema> idMap = electiveRankingsFromUserRoleIds.stream()
                    .map(CarouselOrderItem::getAssignedCarousel)
                    .filter(Objects::nonNull)
                    .map(Carousel::getCarouselGroup)
                    .map(CarouselGroup::getCarouselGroupOptions)
                    .flatMap(List::stream)
                    .map(CarouselGroupOption::getWorkProjectSeriesSchema)
                    .distinct()
                    .collect(Collectors.toMap(
                            WorkProjectSeriesSchema::getId,
                            Function.identity()
                    ));

            Map<Carousel, List<CarouselOrderItem>> orderItemsGroupedByCarousel = groupByCarousel(electiveRankingsFromUserRoleIds);

            List<Carousel> carouselList = getCarousels(session, orderItemsGroupedByCarousel.keySet().stream().map(Carousel::getId).collect(Collectors.toSet()));

            String carouselGroupName = carouselList.stream().map(Carousel::getCarouselGroup).findFirst().map(CarouselGroup::getName).orElse("No Name");
            // HACK TO FIND THE YEARGROUP NUMBER IN THE CAROUSEL GROUP NAME
            int spaceIndex = carouselGroupName.lastIndexOf(" ");
            int i = Integer.parseInt(carouselGroupName.substring(spaceIndex + 1));
            List<StudentDTO> studentDTOList = StudentService.getStudentDTOs(userRoles, session, i);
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
                .map(CarouselOrderItem::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getId)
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

    private List<ElectiveDTO> createElectiveDTOFlatList(Map<UUID, WorkProjectSeriesSchema> idMap, List<Carousel> carouselList, Map<Carousel, List<CarouselOrderItem>> orderItemsGroupedByCarousel) {
        Map<Long, ElectiveDTO> responseMap = new HashMap<>();
        for (Carousel carousel : carouselList) {
            List<ElectiveDTO> intermediateList = new ArrayList<>();
            for (CarouselOption option : carousel.getOptions()) {
                Long optionId = option.getId();
                UUID courseUuid = option.getWorkProjectSeriesSchema().getId();
                String courseDescription = ElectiveDTO.getSubjectDescription(idMap.get(courseUuid).getWorkTaskType());
                Integer carouselOrdinal = option.getCarousel().getCarouselOrdinal();
                ElectiveDTO nextElectiveDTO = new ElectiveDTO().setId(optionId).setCarouselOrdinal(carouselOrdinal).setCourseId(courseUuid.toString()).setName(courseDescription);
                responseMap.put(optionId, nextElectiveDTO);
                intermediateList.add(nextElectiveDTO);
            }
            orderItemsGroupedByCarousel.get(carousel).forEach(serviceProductSeriesOrderItem -> {
                Long id = serviceProductSeriesOrderItem.getCarouselOption().getId();
                responseMap.get(id).addSubscriber(serviceProductSeriesOrderItem.getCarouselOrder().getUserPartyRole().getId());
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
        return (int) (electiveDTO.getId() - electiveDTO1.getId());
    }

    public List<ElectivePreferenceDTO> putCarouselAssignments(List<ElectivePreferenceDTO> updatedCarouselAssignmentList) {
        Map<Long, List<ElectivePreferenceDTO>> updatedCarouselAssignmentMap = updatedCarouselAssignmentList.stream().collect(Collectors.groupingBy(ElectivePreferenceDTO::getUserRoleId));
    List<ElectivePreferenceDTO> responseList = new ArrayList<>();

        sessionFactory.inTransaction(session -> {
            Set<CarouselOrder> updatedRankings = new HashSet<>();

            List<CarouselOrder> electiveRankingsFromPartyIds = Find.findCarouselOrdersFromUserRoleIds(session, updatedCarouselAssignmentMap.keySet());

            // Order Items have a composite key so we need a nested map of service user ID, then schema UUID.
            Map<Long, Map<Integer, CarouselOrderItem>> userRoleIdPreferencePositionMap = electiveRankingsFromPartyIds.stream().collect(Collectors.toMap(
                    serviceProductSeriesOrder -> serviceProductSeriesOrder.getUserPartyRole().getId(),
                    electiveRanking -> electiveRanking.getOrderItems().stream().collect(Collectors.toMap(
                            CarouselOrderItem::getPreferencePosition,
                            Function.identity()
                    ))
            ));
            Set<Long> carouselOptionIdSet = updatedCarouselAssignmentMap.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::getAssignedCarouselOptionId).collect(Collectors.toSet());

            List<CarouselOption> carouselOptionList = Find.findCarouselOptionsByIdSet(session, carouselOptionIdSet);
            Map<Long, CarouselOption> idMap = carouselOptionList.stream().collect(Collectors.toMap(
                            CarouselOption::getId,
                            carouselOption -> carouselOption
                    ));

            Set<UUID> orderItemIds = updatedCarouselAssignmentMap.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::getCourseId).map(UUID::fromString).collect(Collectors.toSet());


            boolean addThisRanking = false;
            for (ElectivePreferenceDTO electivePreferenceDTO : updatedCarouselAssignmentList) {
                Long userRoleId = electivePreferenceDTO.getUserRoleId();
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
        List<Long> carouselOptionIdList = optionRotationDTO.carouselOptionIdList();
        Integer rotationDirection = optionRotationDTO.rotationDirection();
        List<Long> studentIdList = optionRotationDTO.studentIdList();
        List<ElectivePreferenceDTO> updatedEnrollmentsList = new ArrayList<>();
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            List<CarouselOption> carouselOptionsByIdSet = Find.findCarouselOptionsByIdSet(session, new HashSet<>(carouselOptionIdList));
            Map<Integer, CarouselOption> carouselOrdinalTorCarouselOptionMap = carouselOptionsByIdSet.stream().collect(Collectors.toMap(
                    carouselOption -> carouselOption.getCarousel().getCarouselOrdinal(),
                    carouselOption -> carouselOption
            ));
            List<Integer> orderedOrdinalList = carouselOrdinalTorCarouselOptionMap.keySet().stream().sorted(Comparator.naturalOrder()).toList();
            Map<Long, List<CarouselOrderItem>> studentIdToOrderItemList = Find.findServiceProductOrderItemsFromUserRoleIds(session, new HashSet<>(studentIdList)).stream().collect(Collectors.groupingBy(spcoi -> spcoi.getCarouselOrder().getUserPartyRole().getId()));
            Set<UUID> carouselIdSet = carouselOptionsByIdSet.stream().map(CarouselOption::getCarousel).map(Carousel::getId).collect(Collectors.toSet());
            List<CarouselOption> carouselOptionsByCarouselIdSet = Find.findCarouselOptionsByCarouselIdSet(session, carouselIdSet);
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
                UUID schemaId = carouselOption.getWorkProjectSeriesSchema().getId();
                return carouselIdToOptionListMap.get(carouselId).stream().filter(carOp -> carOp.getWorkProjectSeriesSchema().getId().equals(schemaId)).findAny().orElseThrow();
            };
            List<CarouselOrderItem> updatedOrderItemList = new ArrayList<>();
            for (CarouselOption carouselOption : carouselOptionsByIdSet) {
                Long carouselOptionId = carouselOption.getId();
                CarouselOption updatedCarouselOption = carouselOptionMapper.apply(carouselOption);
                for (Long studentId : studentIdList) {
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
            List<CarouselGroup> allCarouselGroups = Find.findAllCarouselGroups(session);
            allCarouselGroups.stream().map(CarouselGroup::convertToDto).forEach(responseList::add);
        }
        return responseList;
    }

    @Transactional
    public ResponseEntity<List<List<Integer>>> getCoAppearanceMatrix(Integer levelOrdinal) {
        List<CarouselOrderItem> byWorkProjectSeriesSchemaWorkTaskTypeKnowledgeLevelLevelOrdinal = carouselOrderItemRepository.findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_LevelOrdinal(levelOrdinal);
        Map<Long, List<CarouselOrderItem>> collect = byWorkProjectSeriesSchemaWorkTaskTypeKnowledgeLevelLevelOrdinal.stream().collect(Collectors.groupingBy(carouselOrderItem -> carouselOrderItem.getCarouselOrder().getUserPartyRole().getId()));
        List<Set<CarouselOrderItem>> list = collect.values().stream().map(HashSet::new).map(set -> set.stream().filter(CarouselOrderItem::isActive).collect(Collectors.toSet())).toList();
        CarouselGroup carouselGroup = list.stream().flatMap(Set::stream).map(CarouselOrderItem::getAssignedCarousel).filter(Objects::nonNull).map(Carousel::getCarouselGroup).findFirst().orElse(null);
               if (carouselGroup == null) return ResponseEntity.notFound().build();
        int numberOfCarousels = carouselGroup.getCarousels().size();
        Map<WorkProjectSeriesSchema, CarouselElement<WorkProjectSeriesSchema>> elementMap = ElectiveCarouselOptimisation.getWorkProjectSeriesSchemaCarouselElementMap(carouselGroup);
        List<Set<CarouselElement<WorkProjectSeriesSchema>>> elementSetList = list.stream().map(set -> set.stream().map(carouselOrderItem -> elementMap.get(carouselOrderItem.getWorkProjectSeriesSchema())).collect(Collectors.toSet())).toList();
        Map<CarouselElement<WorkProjectSeriesSchema>, Integer> splitPointMap = ElectiveCarouselOptimisation.getSplitPointMap(new HashSet<>(elementMap.values()));
        GraphAffinityCarouselMatrix<WorkProjectSeriesSchema> workProjectSeriesSchemaGraphAffinityCarouselMatrix = new GraphAffinityCarouselMatrix<>(new HashSet<>(elementMap.values()), numberOfCarousels, elementSetList, splitPointMap);
        List<List<Integer>> coAppearanceCountMatrix = workProjectSeriesSchemaGraphAffinityCarouselMatrix.getCoAppearanceCountMatrix();

        return ResponseEntity.ok(coAppearanceCountMatrix);
    }
}
