package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Party.Party;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PartyToWorkTaskTypeToPartyClassificationId implements Serializable {
    private static final long serialVersionUID = 6595326386174341323L;

    @ManyToOne
    @JoinColumn(name = "id")
    private Party id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToPartyClassificationSet classificationSetId;

    public Party getId() {
        return id;
    }

    public WorkTaskTypeToPartyClassificationSet getClassificationSetId() {
        return classificationSetId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        PartyToWorkTaskTypeToPartyClassificationId entity = (PartyToWorkTaskTypeToPartyClassificationId) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.classificationSetId, entity.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, classificationSetId);
    }

}