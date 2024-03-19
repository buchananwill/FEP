package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyNode;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnit;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public abstract class Party implements Nameable, LongIdentifiable {

    @Id
    @GeneratedValue
    protected Long id;
    private LocalDate dateOfBirth;

    @OneToMany(mappedBy = "party", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PartyNode> partyNodes = new ArrayList<>();
    @OneToMany(mappedBy = "party")
    private Set<WorkTaskSeriesUnit> workTaskSeriesUnit = new HashSet<>();

    public List<PartyNode> getPartyGraphNodes() {
        return partyNodes;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Party party)) return false;
        return Objects.equals(id, party.getId());
    }

    public Long getId() {
        return id;
    }

    public abstract String getPartyType();

    public Collection<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnit;
    }

    @OneToOne(mappedBy = "party", optional = false, cascade = CascadeType.ALL)
    private WorkSeriesBundleDelivery workSeriesBundleDelivery;

    public WorkSeriesBundleDelivery getWorkSeriesBundleDelivery() {
        return workSeriesBundleDelivery;
    }

    public void setWorkSeriesBundleDelivery(WorkSeriesBundleDelivery workSeriesBundleDelivery) {
        this.workSeriesBundleDelivery = workSeriesBundleDelivery;
    }
}
