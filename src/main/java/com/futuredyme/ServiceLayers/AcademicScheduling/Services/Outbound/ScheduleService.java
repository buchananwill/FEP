package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.BuildMetric;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.QueueTreeNode;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.Data.Generic.ServiceScheduling.Schedule;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProduct;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.*;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final SessionFactory sessionFactory;

    public ScheduleService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<LessonCycleDTO> getAllLessonCycles(Integer id) {
        List<LessonCycleDTO> responseList = new ArrayList<>();
        sessionFactory.inTransaction(session -> {
            List<ServiceProductCycle> fromServiceProductCycle = session.createSelectionQuery("from ServiceProductCycle spc " +
                            "join Schedule s on spc.schedule = s " +
                            "where s.id = :id", ServiceProductCycle.class)
                    .setParameter("id", id)
                    .getResultList();

            fromServiceProductCycle.stream().map(this::extractLessonCycleDTO).forEach(responseList::add);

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
                        knowledgeDomainListEntry.getValue().stream().map(ServiceProductCycleNodeLink::getServiceProductCycle).map(ServiceProductCycle::getDomainBandwidthToken).distinct().mapToInt(KnowledgeDomainBandwidthToken::getValue).map(integer -> integer*taskSize).sum()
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

    public List<LessonCycleDTO> swapTwoPeriods(List<Integer> swapData) {
        int returnCode = 500;
        Integer scheduleId = swapData.get(2);
        Transaction tx = null;
        swapData.forEach(swapDatum -> System.out.println("Datum: " + swapDatum));
        List<LessonCycleDTO> updatedLessonCycles = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            CycleSubspan cycleSubspan = session.createSelectionQuery("from CycleSubspan css " +
                            "where css.id = :id1", CycleSubspan.class)
                    .setParameter("id1", swapData.get(0))
                    .uniqueResult();
            List<CycleSubspanGroup> cycleSubspanGroups = cycleSubspan.getCycleSubspanJoins().stream()
                    .map(CycleSubspanJoin::getCycleSubspanGroup)
                    .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize() == 2)
                    .map(CycleSubspanGroup::getCycleSubspanJoins)
                    .flatMap(Set::stream)
                    .map(CycleSubspanJoin::getCycleSubspan)
                    .map(CycleSubspan::getCycleSubspanJoins)
                    .flatMap(Set::stream)
                    .map(CycleSubspanJoin::getCycleSubspanGroup)
                    .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize() == 1)
                    .distinct()
                    .toList();
            if (cycleSubspanGroups.size() == 2) {
                CycleSubspanGroup cycleSubspanGroup1 = cycleSubspanGroups.get(0);
                CycleSubspanGroup cycleSubspanGroup2 = cycleSubspanGroups.get(1);
                List<ServiceProduct> serviceProductList1 = session.createSelectionQuery("from ServiceProduct sp " +
                                "join CycleSubspanGroup csg on sp.cycleSubSpanGroup = csg " +
                                "join Schedule s on sp.schedule = s " +
                                "where csg = :group1 " +
                                "and s.id = :scheduleId", ServiceProduct.class)
                        .setParameter("group1", cycleSubspanGroup1)
                        .setParameter("scheduleId", scheduleId)
                        .getResultList();
                List<ServiceProduct> serviceProductList2 = session.createSelectionQuery("from ServiceProduct sp " +
                                "join CycleSubspanGroup csg on sp.cycleSubSpanGroup = csg " +
                                "join Schedule s on sp.schedule = s " +
                                "where csg = :group2 " +
                                "and s.id = :scheduleId", ServiceProduct.class)
                        .setParameter("group2", cycleSubspanGroup2)
                        .setParameter("scheduleId", scheduleId)
                        .getResultList();
                clearAllDeliveries(serviceProductList1, session);
                clearAllDeliveries(serviceProductList2, session);
                replaceAllDeliveries(serviceProductList1, cycleSubspanGroup2);
                replaceAllDeliveries(serviceProductList2, cycleSubspanGroup1);
                Set<ServiceProductCycle> updatedServiceProductCycles = new HashSet<>();
                serviceProductList1.stream().map(ServiceProduct::getServiceProductCycle).forEach(updatedServiceProductCycles::add);
                serviceProductList2.stream().map(ServiceProduct::getServiceProductCycle).forEach(updatedServiceProductCycles::add);
                updatedServiceProductCycles.stream().map(this::extractLessonCycleDTO).forEach(updatedLessonCycles::add);
            }
            session.flush();
            returnCode = 201;

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
        }
        return updatedLessonCycles;
    }

    private static void replaceAllDeliveries(List<ServiceProduct> serviceProductList1, CycleSubspanGroup cycleSubspanGroup2) {
        for (ServiceProduct serviceProduct : serviceProductList1) {
            serviceProduct.setCycleSubSpanGroup(cycleSubspanGroup2);
            serviceProduct.generateDeliveries();
        }
    }

    private void clearAllDeliveries(List<ServiceProduct> serviceProductList, Session session) {
        serviceProductList.stream().map(ServiceProduct::clearDeliveries).flatMap(Set::stream).forEach(session::remove);
        session.flush();
    }

    private LessonCycleDTO extractLessonCycleDTO(ServiceProductCycle serviceProductCycle) {
        Map<Long, String> periodIdToVenuAssignmentUuidMap = serviceProductCycle.getAllSubspans().stream().map(CycleSubspan::getId).collect(Collectors.toMap(
                key -> key,
                key -> ""
        ));
        int requiredNumberOfPeriods = serviceProductCycle.getServiceProductCycleSchema().getSpanAllocationsPerCycle();
        String cycleName = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain().getName() +
                ", Year " +
                serviceProductCycle.getServiceProductCycleSchema().getKnowledgeLevel().getLevelOrdinal();
        UUID id = serviceProductCycle.getId();
        KnowledgeDomain knowledgeDomain = serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain();
        List<Integer> list = serviceProductCycle.getAllProducts().stream().map(ServiceProduct::getProviderPartyRole).map(ProviderPartyRole::getId).toList();
        return new LessonCycleDTO(periodIdToVenuAssignmentUuidMap, new ArrayList<>(), list, requiredNumberOfPeriods, cycleName, knowledgeDomain.getName(), id.toString() );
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
