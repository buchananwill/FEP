package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Faculty extends GroupOfParties {

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Set<Department> departments = new HashSet<>();

    public Faculty() {
    }

    public Set<Department> getDepartments() {
        return departments;
    }

    public void setDepartments(Set<Department> departmentSet) {
        this.departments = departmentSet;
    }
}
