package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import com.futuredyme.Data.Generic.Party.Type.Person;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@Entity
public class FormGroup extends GroupOfParties {

    @OneToOne
    @JoinColumn(name = "party_id")
    private Person formTutor;

    public Person getFormTutor() {
        return formTutor;
    }

    public void setFormTutor(Person formTutor) {
        this.formTutor = formTutor;
    }

    public FormGroup() {
    }
}
