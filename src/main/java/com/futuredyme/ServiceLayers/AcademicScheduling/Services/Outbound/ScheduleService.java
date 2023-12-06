package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.BuildMetric;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.QueueTreeNode;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.Data.Generic.ServiceScheduling.Schedule;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocation;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProduct;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductDelivery;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.*;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final SessionFactory sessionFactory;

    public ScheduleService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<LessonCycleDTO> getAllLessonCycles(Integer scheduleId) {
        List<LessonCycleDTO> responseList = new ArrayList<>();
        sessionFactory.inTransaction(session -> {
            List<ServiceProductDelivery> serviceProductDeliveriesByScheduleId = HibernateQuery.findServiceProductDeliveriesByScheduleId(session, scheduleId);

            Map<ServiceProductCycle, List<ServiceProductDelivery>> serviceProductCycleListMap = serviceProductDeliveriesByScheduleId.stream().collect(Collectors.groupingBy(serviceProductDelivery -> serviceProductDelivery.getServiceProduct().getServiceProductCycle()));

            List<ServiceProductCycle> serviceProductCyclesById = HibernateQuery.findServiceProductCyclesById(session, serviceProductCycleListMap.keySet().stream().map(ServiceProductCycle::getId).collect(Collectors.toSet()));

            Map<ServiceProductCycle, UUID> serviceProductCycleToSchemaUUIDMap = serviceProductCyclesById.stream().collect(Collectors.toMap(
                    item -> item,
                    item -> item.getServiceProductCycleSchema().getId()
            ));

            Map<UUID, List<SpanAllocation>> spanAllocationsByServiceProductCycleSchemaIds = HibernateQuery.findSpanAllocationsByServiceProductCycleSchemaIds(session, new HashSet<>(serviceProductCycleToSchemaUUIDMap.values()));

            serviceProductCyclesById.stream().map(serviceProductCycle -> LessonCycleDTO.extractLessonCycleDTOWithMaps(serviceProductCycle, serviceProductCycleListMap, serviceProductCycleToSchemaUUIDMap, spanAllocationsByServiceProductCycleSchemaIds)).forEach(responseList::add);

        });
        responseList.sort(Comparator.comparing(LessonCycleDTO::name));
        return responseList;
    }

    public BuildMetricDto getBuildMetricDto(Integer scheduleId) {
        BuildMetricDto buildMetricDto = null;
        try (Session session = sessionFactory.openSession()) {
            BuildMetric buildMetric = session.createSelectionQuery("from BuildMetric bm " +
                            "join Schedule s on s = bm.schedule " +
                            "where s.id = :id", BuildMetric.class)
                    .setParameter("id", scheduleId)
                    .uniqueResult();

            List<QueueTreeNode> queueTreeNodeList = session.createSelectionQuery("from QueueTreeNode qtn " +
                            "join BuildMetric bm on qtn.buildMetric = bm " +
                            "where bm.id = :id", QueueTreeNode.class)
                    .setParameter("id", buildMetric.getId())
                    .getResultList();

            List<QueueTreeNodeDto> queueTreeNodeDtoList = queueTreeNodeList.stream().sorted(Comparator.comparing(QueueTreeNode::getNodeNumber)).map(this::extractQtreeNodeDto).toList();
            buildMetricDto = new BuildMetricDto(
                    buildMetric.getId(),
                    buildMetric.getFinalState().toString(),
                    buildMetric.getTotalAllocationLoops(),
                    scheduleId,
                    queueTreeNodeDtoList
            );

        }
        return buildMetricDto;
    }

    private QueueTreeNodeDto extractQtreeNodeDto(QueueTreeNode queueTreeNode) {
        UUID id = queueTreeNode.getId();
        Integer nodeNumber = queueTreeNode.getNodeNumber();
        Integer degreeOfNesting = queueTreeNode.getDegreeOfNesting();
        Integer taskSize = queueTreeNode.getTaskSize();
        int batchSize = queueTreeNode.getServiceProductCycleNodeLinks().size();
        int totalAllocationArea = taskSize * batchSize;
        Integer failureCount = Optional.ofNullable(queueTreeNode.getFailureCount()).orElse(0);
        Integer successCount = Optional.ofNullable(queueTreeNode.getSuccessCount()).orElse(0);
        int netFailureCount = failureCount - successCount + 1;
        Integer yearGroup = queueTreeNode.getServiceProductCycleNodeLinks().stream()
                .map(ServiceProductCycleNodeLink::getServiceProductCycle)
                .map(ServiceProductCycle::getServiceProductCycleSchema)
                .map(ServiceProductCycleSchema::getKnowledgeLevel)
                .map(KnowledgeLevel::getLevelOrdinal)
                .findFirst().orElse(-1);

        Map<KnowledgeDomain, List<ServiceProductCycleNodeLink>> collect = queueTreeNode.getServiceProductCycleNodeLinks().stream().collect(Collectors.groupingBy(serviceProductCycleNodeLink -> serviceProductCycleNodeLink.getServiceProductCycle().getServiceProductCycleSchema().getKnowledgeDomain()));
        List<StringIntegerTuple> knowledgeDomainNameBandwidthMap = collect.entrySet().stream().map(knowledgeDomainListEntry ->
                new StringIntegerTuple(
                        knowledgeDomainListEntry.getKey().getName(),
                        knowledgeDomainListEntry.getValue().stream().map(ServiceProductCycleNodeLink::getServiceProductCycle).map(ServiceProductCycle::getCategoryBandwidthRecord).distinct().mapToInt(KnowledgeDomainBandwidthToken::getValue).map(integer -> integer*taskSize).sum()
                )
        ).toList();

        return new QueueTreeNodeDto(
                id.toString(),
                nodeNumber,
                taskSize,
                degreeOfNesting,
                netFailureCount,
                batchSize,
                totalAllocationArea,
                yearGroup,
                knowledgeDomainNameBandwidthMap


        );
    }
/**
 * Needs only one cycleSubspan ID, and the schedule ID.
 * TODO Modify Function to operation of a supplied set of ids, rather than fetching them internally.
 * */
    public List<LessonCycleDTO> invertPeriodsInADouble(List<Integer> swapData) {
        int returnCode = 500;
        Integer scheduleId = swapData.get(2);
        Integer firstPeriod = swapData.get(0);
        Transaction tx = null;
        swapData.forEach(swapDatum -> System.out.println("Datum: " + swapDatum));
        List<LessonCycleDTO> updatedLessonCycles = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            CycleSubspan firstCycleSubspan = HibernateQuery.findCycleSubspanById(session, (long) firstPeriod);

            // Get the joins with the first period involved
            List<CycleSubspanJoin> firstListOfJoins = HibernateQuery.findCycleSubspanJoinsBySubspanId(session, (long) firstPeriod);

            Set<Integer> cycleSubspanGroupIdSet = firstListOfJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());

            // Get all the groups from these joins
            List<CycleSubspanGroup> cycleSubspanGroupsByIds = HibernateQuery.findCycleSubspanGroupsByIds(session, cycleSubspanGroupIdSet);

            Set<Integer> groupIdSet = cycleSubspanGroupsByIds.stream().map(CycleSubspanGroup::getId).collect(Collectors.toSet());

            // Get all the joins pertaining to any of these groups
            List<CycleSubspanJoin> cycleSubspanJoinsByGroupIds = HibernateQuery.findCycleSubspanJoinsByGroupIds(session, groupIdSet);

            // Group the joins according to their group.
            Map<CycleSubspanGroup, List<CycleSubspanJoin>> cycleSubspanGroupListMap = cycleSubspanJoinsByGroupIds.stream().collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspanGroup));

            // Find the first singleton Group
            CycleSubspanGroup firstCycleSubspanGroup = cycleSubspanGroupListMap.entrySet().stream().filter(entry -> entry.getValue().size() == 1).findFirst().orElseThrow().getKey();

            // Find the group with two joins
            Optional<Map.Entry<CycleSubspanGroup, List<CycleSubspanJoin>>> cycleSubspanGroupListEntry = cycleSubspanGroupListMap.entrySet().stream().filter(entry -> entry.getValue().size() == 2).findFirst();

            // We should have precisely two cycleSubspans, which are part of a double.
            List<CycleSubspan> cycleSubspans = cycleSubspanGroupListEntry.orElseThrow().getValue().stream().map(CycleSubspanJoin::getCycleSubspan).distinct().sorted().toList();

            // Find second singleton group
            CycleSubspan secondCycleSubspan = cycleSubspans.get(0).equals(firstCycleSubspan) ? cycleSubspans.get(1) : cycleSubspans.get(0);
            List<CycleSubspanJoin> secondListOfJoins = HibernateQuery.findCycleSubspanJoinsBySubspanId(session, secondCycleSubspan.getId());
            Set<Integer> secondGroupIdSet = secondListOfJoins.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());
            List<CycleSubspanJoin> secondCompleteJoinsList = HibernateQuery.findCycleSubspanJoinsByGroupIds(session, secondGroupIdSet);
            Map<CycleSubspanGroup, List<CycleSubspanJoin>> secondGroupListMap = secondCompleteJoinsList.stream().collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspanGroup));
            CycleSubspanGroup secondCycleSubspanGroup = secondGroupListMap.entrySet().stream().filter(entry -> entry.getValue().size() == 1).findFirst().orElseThrow().getKey();


            List<ServiceProduct> serviceProductList1 = HibernateQuery.findServiceProductsFromCycleSubspanGroupAndScheduleId(session, firstCycleSubspanGroup, scheduleId);
            List<ServiceProduct> serviceProductList2 = HibernateQuery.findServiceProductsFromCycleSubspanGroupAndScheduleId(session, secondCycleSubspanGroup, scheduleId);

            List<ServiceProduct> serviceProducts = new ArrayList<>(serviceProductList1);
            serviceProducts.addAll(serviceProductList2);
            Set<Long> serviceProductIdSet = serviceProducts.stream().map(ServiceProduct::getId).collect(Collectors.toSet());

            // Find and remove the deliveries.
            List<ServiceProductDelivery> serviceProductDeliveriesByServiceProductIds = HibernateQuery.findServiceProductDeliveriesByServiceProductIds(session, serviceProductIdSet);
            serviceProductDeliveriesByServiceProductIds.forEach(session::remove);
            session.flush();

            // Replace the new deliveries.
            replaceAllDeliveries(serviceProductList1, secondCycleSubspanGroup);
            replaceAllDeliveries(serviceProductList2, firstCycleSubspanGroup);

            // Retrieve the data for the Service Product Cycles.
            Set<UUID> serviceProductCycleIdSet = serviceProducts.stream().map(ServiceProduct::getServiceProductCycle).map(ServiceProductCycle::getId).collect(Collectors.toSet());
            List<ServiceProductCycle> serviceProductCyclesById = HibernateQuery.findServiceProductCyclesById(session, serviceProductCycleIdSet);
            Map<ServiceProductCycle, List<ServiceProductDelivery>> serviceProductCycleListMap = HibernateQuery.findServiceProductDeliveriesByServiceProductCycleIdSet(session, serviceProductCycleIdSet).stream().collect(Collectors.groupingBy(spd -> spd.getServiceProduct().getServiceProductCycle()));
            Map<ServiceProductCycle, UUID> serviceProductCycleToSchemaIdMap = serviceProductCycleListMap.keySet().stream().collect(Collectors.toMap(
                    Function.identity(),
                    serviceProductCycle -> serviceProductCycle.getServiceProductCycleSchema().getId()
            ));
            Map<UUID, List<SpanAllocation>> spanAllocationsByServiceProductCycleSchemaIds = HibernateQuery.findSpanAllocationsByServiceProductCycleSchemaIds(session, new HashSet<>(serviceProductCycleToSchemaIdMap.values()));

            // Map the data to the LessonCycleDTOs
            serviceProductCyclesById.stream().map(serviceProductCycle -> LessonCycleDTO.extractLessonCycleDTOWithMaps(serviceProductCycle, serviceProductCycleListMap, serviceProductCycleToSchemaIdMap, spanAllocationsByServiceProductCycleSchemaIds)).forEach(updatedLessonCycles::add);

            session.flush();
            returnCode = 201;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
        }
        return updatedLessonCycles;
    }

    private static CycleSubspanGroup getCycleSubspanGroup(Map<Integer, List<CycleSubspanJoin>> groupIdToJoinsMap, int sizeOfGroup) {
        Map.Entry<Integer, List<CycleSubspanJoin>> integerListEntry = groupIdToJoinsMap.entrySet().stream().filter(csjEntry -> csjEntry.getValue().size() == sizeOfGroup).findFirst().orElseThrow();
        return integerListEntry.getValue().get(0).getCycleSubspanGroup();
    }

    @NotNull
    private static Map<Integer, List<CycleSubspanJoin>> getCycleSubspanGroupIdListMap(List<CycleSubspanJoin> cycleSubspanJoinList) {
        Map<Integer, List<CycleSubspanJoin>> groupIdToJoinsMap = cycleSubspanJoinList.stream().collect(Collectors.groupingBy(csj -> csj.getCycleSubspanGroup().getId()));
        return groupIdToJoinsMap;
    }

    private static List<ServiceProductDelivery> replaceAllDeliveries(List<ServiceProduct> serviceProductList, CycleSubspanGroup cycleSubspanGroup) {
        List<ServiceProductDelivery> updatedDeliveries = new ArrayList<>();
        for (ServiceProduct serviceProduct : serviceProductList) {
            serviceProduct.setCycleSubSpanGroup(cycleSubspanGroup);
            updatedDeliveries.addAll(serviceProduct.generateDeliveries());
        }
        return updatedDeliveries;
    }

    private void clearAllDeliveries(List<ServiceProduct> serviceProductList, Session session) {
        serviceProductList.stream().map(ServiceProduct::clearDeliveries).flatMap(Set::stream).forEach(session::remove);
        session.flush();
    }

    public TabularDTO<String, PeriodDTO> getAllPeriodsInCycle() {
        List<CellDataAndMetaData<PeriodDTO>> responseList = new ArrayList<>();
        TabularDTO<String, PeriodDTO> responseObject = new TabularDTO<>(0, 0, new ArrayList<>(), new ArrayList<>());
        Transaction tx = null;
        try (Session session = sessionFactory.openSession();) {
            tx = session.beginTransaction();
            List<CycleSubspan> fromCycleSubspan = session.createSelectionQuery("from CycleSubspan ", CycleSubspan.class)
                    .getResultList();
            tx.commit();

            if (fromCycleSubspan.isEmpty()) return responseObject;
            List<CycleSubspan> toSort = new ArrayList<>(fromCycleSubspan);
            toSort.sort(Comparator.naturalOrder());
            int row = 0;
            int maxRow = 0;
            int col = 0;
            int currentDay = toSort.get(0).getZeroIndexedCycleDay();
            List<String> headerData = new ArrayList<>();
            headerData.add(toSort.get(0).getDayOfWeek().toString() + " (" + col + ")");
            for (CycleSubspan cycleSubSpan : toSort) {
                if (cycleSubSpan.getZeroIndexedCycleDay() != currentDay) {
                    maxRow = Math.max(maxRow, row);
                    col++;
                    row = 0;
                    currentDay = cycleSubSpan.getZeroIndexedCycleDay();
                    headerData.add(cycleSubSpan.getDayOfWeek().toString() + " (" + col + ")");
                }
                PeriodDTO periodDTO = new PeriodDTO(cycleSubSpan.getId())
                        .setDayOfCycle(cycleSubSpan.getZeroIndexedCycleDay())
                        .setCycleLengthInDays(cycleSubSpan.getParentCycle().getCycleLengthInDays())
                        .setStartTime(cycleSubSpan.getStartTime())
                        .setEndTime(cycleSubSpan.getEndTime())
                        .setDayOfWeek(cycleSubSpan.getDayOfWeek().toString())
                        .setDescription("P" + (row+1));
                responseList.add(new CellDataAndMetaData<>(periodDTO, row, col));
                    row++;
            }

            responseObject = new TabularDTO<>(maxRow, headerData.size(), headerData, responseList);


        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        }
        return responseObject;
    }


    public ScheduleInstance getScheduleInstance(Integer userRoleId) {
        Session session = sessionFactory.openSession();

        ScheduleInstance scheduleInstance = null;
        try {
            List<String> cellContentList = session.createSelectionQuery(
                            "select sptn " +
                                    " from ServiceProductCycle as spc " +
                                    "join spc.serviceProducts as sp " +
                                    "join spc.serviceProductCycleSchema as spcs " +
                                    "join spcs.serviceProductType.name as sptn " +
                                    "join sp.cycleSubSpanGroup as csg " +
                                    "join CycleSubspanJoin as csj on csj.cycleSubspanGroup = csg " +
                                    "join csj.cycleSubspan as css " +
                                    "join spc.serviceProductCycleEnrollments as esur " +
                                    "where esur.userPartyRole.id = :id " +
                                    "order by css.id", String.class)
                    .setParameter("id", userRoleId)
                    .getResultList();

            List<ScheduleCell> scheduleCellList = cellContentList.stream().map(subjectName -> {
                ScheduleCell scheduleCell = new ScheduleCell();
                scheduleCell.setPrincipalValue(StringUtils.toTitleCase(subjectName));
                scheduleCell.setLeftBottom("Te.");
                scheduleCell.setRightBottom("Rm.");
                return scheduleCell;
            }).toList();

            List<String> headerCells = new ArrayList<>();
            headerCells.add("Period");
            for (int i = 0; i < 10; i++) {
                int dayValue = i % 5 + 1;
                headerCells.add(DayOfWeek.of(dayValue).toString());
            }
            scheduleInstance = new ScheduleInstance();
            scheduleInstance.setHeaderLabels(headerCells);
            List<List<ScheduleCell>> tableRows = scheduleInstance.getTableRows();
            for (int i = 0; i < 6; i++) {
                List<ScheduleCell> scheduleCells = getRowOfCells(i, scheduleCellList);
                tableRows.add(scheduleCells);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
        session.close();

        }

        return scheduleInstance;

    }

    @NotNull
    private static List<ScheduleCell> getRowOfCells(int rowIndex, List<ScheduleCell> scheduleCellList) {
        List<ScheduleCell> scheduleCells = new ArrayList<>();
        ScheduleCell rowLabelCell = new ScheduleCell();
        rowLabelCell.setPrincipalValue(String.valueOf(rowIndex +1));
        rowLabelCell.setLeftBottom("Te.");
        rowLabelCell.setRightBottom("Rm.");
        scheduleCells.add(rowLabelCell);
        for (int j = 0; j < 10; j++) {
            ScheduleCell scheduleCell = scheduleCellList.get(rowIndex + j * 6);
            scheduleCells.add(scheduleCell);
        }
        return scheduleCells;
    }

    public List<Integer> getListOfScheduleIds() {
        List<Integer> responseList = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            session.createSelectionQuery("from Schedule ", Schedule.class)
                    .getResultList()
                    .forEach(schedule -> responseList.add(schedule.getId()));
        }
        return responseList;
    }
}
