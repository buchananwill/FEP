package com.futuredyme.EducationScheduling.DataAnalysis;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.EducationScheduling.BuildManager.WorkTaskTypeCycleSubspanBandwidthLimitSource;
import com.futuredyme.EducationScheduling.BuildManager.WorkTaskTypeGraphComponent;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.*;
import java.util.stream.Collectors;

public class WorkTaskTypeBandwidthGraphAnalysis implements WorkTaskTypeCycleSubspanBandwidthLimitSource {
    private final Set<WorkTaskType> globalSet;

    /*
     * Objective: given a Set of WorkTaskTypes, determine:
     * 1. The overall maximum supported bandwidth DONE
     * 2. The baseline for any given CycleSubspan DONE
     * 3. The current residual given the state of the schedule build.
     * 4. The total overall capacity.
     * 5. The residual capacity.
     *
     * Sub-objective:
     * 1. Organize the WorkTaskTypes into connected components that share a pool of Role Suitability entities (Asset or Provider).
     * 2. Rank the WorkTaskTypes from most constrained to least constrained, on the max bandwidth, and total schedule capacity.
     * 3. Rank the components on most constrained node, then overall constrained-ness
     * */

    /*
     * Basic component forming loop:
     *
     * 1. Take a WorkTaskType -> Set<WorkTaskType>
     * 2. Query the Roles suitable for this WTT -> Set<Roles>.
     * 3. Query the other WTT these roles are suitable for -> Set<WorkTaskType>.
     * 4. Repeat 2 & 3 until neither set changes on a loop pass.
     *
     * */

    private final Map<Set<WorkTaskType>, Set<Party>> biPartiteComponentMap = new HashMap<>();
    private final Map<CycleSubspan, Set<Party>> partyAvailabilityMap = new HashMap<>();
    private final ProviderRoleType providerRoleType;
    private final Map<WorkTaskType, Set<WorkTaskType>> componentMembershipMap = new HashMap<>();
    private final BiMap<Set<WorkTaskType>, CycleSubspan, Set<Party>> graphComponentCycleSubspanSetBiMap = new HashBiMap<>();
    private final Map<Set<WorkTaskType>, Integer> totalCapacityMap = new HashMap<>();


    public WorkTaskTypeBandwidthGraphAnalysis(Set<WorkTaskType> globalSet, ProviderRoleType providerRoleType) {
        this.globalSet = globalSet;
        this.providerRoleType = providerRoleType;
        prepareDataMaps();
    }

    private void prepareDataMaps() {
        prepareGraphComponentMap();
        computeAvailabilityMap();
        computeComponentMembershipGraph();
    }

    private void prepareGraphComponentMap() {
        Set<WorkTaskType> unViewedWorkTaskTypes = new HashSet<>(globalSet);
        for (WorkTaskType workTaskType : globalSet) {
            if (!unViewedWorkTaskTypes.contains(workTaskType)) continue;
            Set<WorkTaskType> workTaskTypeSet = new HashSet<>();
            Set<Party> partySet = new HashSet<>();
            boolean modification = true;
            Set<WorkTaskType> typesToJoin = new HashSet<>();
            typesToJoin.add(workTaskType);
            while (modification) {
                workTaskTypeSet.addAll(typesToJoin);
                unViewedWorkTaskTypes.removeAll(typesToJoin);
                Set<Party> partiesToAdd = typesToJoin.stream()
                        .map(WorkTaskType::getProviderRoleTypeWorkTaskTypeSuitabilities)
                        .flatMap(Collection::stream)
                        .filter(this::isFocusRole)
                        .map(ProviderRoleTypeWorkTaskTypeSuitability::getParty)
                        .collect(Collectors.toSet());
                modification = partySet.addAll(partiesToAdd);
                if (modification) {
                    typesToJoin.clear();
                    partiesToAdd.stream()
                            .map(Party::getWorkTaskTypeProviderRoleTypeSuitabilities)
                            .flatMap(Set::stream)
                            .filter(this::isFocusRole)
                            .map(ProviderRoleTypeWorkTaskTypeSuitability::getEntityB)
                            .forEach(typesToJoin::add);

                }

            }
            biPartiteComponentMap.put(Set.copyOf(workTaskTypeSet), Set.copyOf(partySet));
        }

    }

    private void computeAvailabilityMap() {
        partyAvailabilityMap.putAll(
                biPartiteComponentMap.values().stream()
                        .flatMap(Set::stream)
                        .map(Party::getProviderRoleAvailabilities)
                        .flatMap(Collection::stream)
                        .filter(this::providerRoleAvailabilityPredicate)
                        .collect(Collectors.groupingBy(ProviderRoleAvailability::getCycleSubspan))
                        .entrySet()
                        .stream().collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> entry.getValue().stream().map(ProviderRoleAvailability::getParty).collect(Collectors.toSet())
                        )));
    }

    private void computeComponentMembershipGraph() {
        for (Set<WorkTaskType> workTaskTypes : biPartiteComponentMap.keySet()) {
            for (WorkTaskType workTaskType : workTaskTypes) {
                componentMembershipMap.put(workTaskType, workTaskTypes);
            }
        }
    }

    private boolean isFocusRole(ProviderRoleTypeWorkTaskTypeSuitability suitability) {
        return suitability.getProviderRoleType().equals(providerRoleType);
    }

    private boolean providerRoleAvailabilityPredicate(ProviderRoleAvailability pra) {
        return pra.getProviderRole().getType().equals(providerRoleType);
    }

    @Override
    public int getAbsoluteBandwidthLimit(WorkTaskType workTaskType) {
        return getParties(workTaskType).size();
    }

    private Set<Party> getParties(WorkTaskType workTaskType) {
        return biPartiteComponentMap.get(getWorkTaskTypeSet(workTaskType));
    }

    public Set<WorkTaskType> getWorkTaskTypeSet(WorkTaskType workTaskType) {
        return Optional.ofNullable(componentMembershipMap.get(workTaskType)).orElseThrow(() -> new IllegalArgumentException(String.format("WorkTaskType %s not included in constructor argument", workTaskType.toString())));
    }

    public WorkTaskTypeGraphComponent getGraphComponent(WorkTaskType workTaskType) {
        return new WorkTaskTypeGraphComponent() {
            @Override
            public Set<WorkTaskType> getWorkTaskTypes() {
                return getWorkTaskTypeSet(workTaskType);
            }

            @Override
            public int getTotalCycleSubspanCapacity() {
                return getTotalWorkTaskTypeCapacity(workTaskType);
            }

            @Override
            public int getCapacity(CycleSubspan cycleSubspan) {
                return getCycleSubspanBandwidthLimit(workTaskType, cycleSubspan);
            }
        };
    }

    @Override
    public int getCycleSubspanBandwidthLimit(WorkTaskType workTaskType, CycleSubspan cycleSubspan) {
        Set<WorkTaskType> graphComponent = getWorkTaskTypeSet(workTaskType);
        return computeCapacityCycleSubspan(graphComponent, cycleSubspan);
    }

    private int computeCapacityCycleSubspan(Set<WorkTaskType> graphComponent, CycleSubspan cycleSubspan) {
        return graphComponentCycleSubspanSetBiMap.computeIfAbsent(graphComponent, cycleSubspan, (k2) -> {
            Set<Party> partySetAll = new HashSet<>(biPartiteComponentMap.get(graphComponent));
            Set<Party> partySetCycleSubspan = partyAvailabilityMap.getOrDefault(k2, new HashSet<>());
            partySetAll.retainAll(partySetCycleSubspan);
            return partySetAll;
        }).size();
    }

    public int getTotalWorkTaskTypeCapacity(WorkTaskType workTaskType) {
        Set<WorkTaskType> graphComponent = getWorkTaskTypeSet(workTaskType);
        return totalCapacityMap.computeIfAbsent(graphComponent, k ->
                partyAvailabilityMap.keySet().stream()
                        .mapToInt(cycleSubspan -> computeCapacityCycleSubspan(graphComponent, cycleSubspan))
                        .sum()
        );
    }
}
