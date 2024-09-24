package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NamedEntityGraph(
        name = CycleSubspanGroup.CYCLE_SUBSPAN_GROUP,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "cycleSubspanJoins")
        }
)
@Entity
@Table(name = "cycle_subspan_group")
@Audited
public class CycleSubspanGroup implements
        CollectionEntity<CycleSubspanGroup, CycleSubspanJoin, CycleSubspan, Long>,
        SelfSerializing<CycleSubspanGroup, CycleSubspanGroupDto, Long>,
        CycleSlice
{
    public static final String CYCLE_SUBSPAN_GROUP = "cycleSubspanGroup";

    @Transient
    private final Map<CycleSlice, Boolean> overlapsCacheMap = new HashMap<>();

    @Column(name = "size", nullable = false)
    private Integer size = 0;

    @OneToMany(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY, mappedBy = "cycleSubspanGroup")
//    @Fetch(FetchMode.SUBSELECT)
    private Set<CycleSubspanJoin> cycleSubspanJoins = new LinkedHashSet<>();

    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "cycleSubspanGroup", orphanRemoval = true)
    private List<StaticDeliveryAllocationItem> staticDeliveryAllocationItems = new ArrayList<>();

    @OneToMany(mappedBy = "cycleSubspanGroup", cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.REFRESH, CascadeType.DETACH}, orphanRemoval = true)
    private List<CycleLayerItem> cycleLayerItems = new ArrayList<>();


    public static @NotNull CycleSubspanGroup createCycleSubspanGroup(List<Long> cycleSubspanIdList, CycleSubspanGroupRepository groupRepository, CycleSubspanRepository subspanRepository) {
        CycleSubspanGroup cycleSubspanGroup = groupRepository.save(new CycleSubspanGroup());
        List<CycleSubspan> cycleSubspanList = subspanRepository.findAllById(cycleSubspanIdList);
        cycleSubspanList.forEach(cycleSubspanGroup::addCycleSubspanJoin);
        return cycleSubspanGroup;
    }

    public CycleSubspanJoin addCycleSubspanJoin(CycleSubspan cycleSubspan) {
        CycleSubspanJoin cycleSubspanJoin = new CycleSubspanJoin(cycleSubspan, this);
        cycleSubspanJoins.add(cycleSubspanJoin);
        onJoinsChange();
        return cycleSubspanJoin;


    }

    public void onJoinsChange() {
        List<CycleSubspanJoin> list = cycleSubspanJoins.stream().sorted(Comparator.comparing(CycleSubspanJoin::getCycleSubspan)).toList();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setJoinOrdinal(i+1);
        }
        this.setSize(cycleSubspanJoins.size());
    }

    /** For <strong>Hibernate</strong> */
    public CycleSubspanGroup() {
    }

    public List<CycleLayerItem> getCycleLayerItems() {
        return cycleLayerItems;
    }

    public void setCycleLayerItems(List<CycleLayerItem> cycleLayerItems) {
        this.cycleLayerItems = cycleLayerItems;
    }

    public List<StaticDeliveryAllocationItem> getStaticDeliveryAllocationItems() {
        return staticDeliveryAllocationItems;
    }

    public void setStaticDeliveryAllocationItems(List<StaticDeliveryAllocationItem> staticDeliveryAllocationItems) {
        this.staticDeliveryAllocationItems = staticDeliveryAllocationItems;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanGroup that)) return false;
        return Objects.equals(id, that.getId());
    }

    public Long getId() {
        return id;
    }


    @Override
    public String toString() {
        return "CycleSubspanGroup{day=" +getCycleDay() + ", " + "start=" + getStartTime() + ", end=" + getEndTime() + '}';
    }

    @Override
    public LocalTime getStartTime() {
        return getCycleSubSpans().stream().sorted().toList().get(0).getStartTime();
    }

    public List<CycleSubspan> getCycleSubspansList() {
        return this.streamCycleSubspans().toList();
    }

    public Set<CycleSubspan> getCycleSubSpans() {
        return cycleSubspanJoins.stream().map(CycleSubspanJoin::getCycleSubspan).collect(Collectors.toSet());
    }

    public Stream<CycleSubspan> streamCycleSubspans() {
        return cycleSubspanJoins.stream().sorted(Comparator.comparing(CycleSubspanJoin::getCycleSubspan)).map(CycleSubspanJoin::getCycleSubspan);
    }

    public int getCycleDay() {
        return getCycleSubspansList().get(0).getZeroIndexedCycleDay();
    }

    @Override
    public LocalTime getEndTime() {
        List<CycleSubspan> periodList = getCycleSubSpans().stream().sorted().toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public boolean overlaps(CycleSlice other) {
        return overlapsCacheMap.computeIfAbsent(other, k -> computeOverlaps(other));
    }

    private Boolean computeOverlaps(CycleSlice otherSlice) {
        if (otherSlice.equals(this)) return true;
        if (getCycleSubspanJoins().isEmpty()) return false;
        if (otherSlice.getCycleDay() != this.getCycleDay()) return false;
        return otherSlice.getStartTime().isBefore(this.getEndTime()) && otherSlice.getEndTime().isAfter(this.getStartTime());
    }

    public List<CycleSubspanJoin> getCycleSubspanJoins() {
        return new ArrayList<>(cycleSubspanJoins);
    }

    public Integer getSize() {
        if (size != null) return size;
        else return cycleSubspanJoins.size();
    }

    protected void setSize(Integer size) {
        this.size = size;
    }

    public DayOfWeek getDayOfWeek() {
        if (cycleSubspanJoins.isEmpty())
            throw new IllegalStateException("Group missing joins: has no day of the week.");
        return cycleSubspanJoins.stream().findFirst().get().getCycleSubspan().getDayOfWeek();
    }

    public Optional<Cycle> getCycle() {
        return cycleSubspanJoins.stream().findFirst().map(CycleSubspanJoin::getCycleSubspan).map(CycleSubspan::getCycle);
    }

    @Override
    public List<CycleSubspanJoin> getIntersectionItems() {
        return getCycleSubspanJoins();
    }

    @Override
    public CycleSubspanGroupDto convertToDto() {
        return CycleSubspanGroupDto.extract(this);
    }
}
