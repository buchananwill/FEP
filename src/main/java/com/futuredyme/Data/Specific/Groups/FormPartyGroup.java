package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@Entity
public class FormPartyGroup extends PartyGroup {

    @OneToOne
    @JoinColumn(name = "party_id")
    private Person formTutor;

    public Person getFormTutor() {
        return formTutor;
    }

    public void setFormTutor(Person formTutor) {
        this.formTutor = formTutor;
    }

    public FormPartyGroup() {
    }
}
