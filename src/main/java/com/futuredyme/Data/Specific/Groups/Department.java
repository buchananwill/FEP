package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Role.Transactional.GroupLeader;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Department extends PartyGroup {

    private String departmentName;
    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<ServiceProductBasis> subjectDomains = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private GroupLeader departmentLeader = new GroupLeader();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Asset departmentHQ;
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Asset> teachingSpaces = new HashSet<>();

    public Department() {
    }

    public Set<ServiceProductBasis> getSubjectDomains() {
        return subjectDomains;
    }

    @PrePersist
    public void generateDepartmentName() {
        if (departmentName==null) {
            if (subjectDomains!=null && !subjectDomains.isEmpty()) {
                String concatAllSubjects = subjectDomains.stream().map(ServiceProductBasis::getName).reduce("", String::concat);
                setDepartmentName(concatAllSubjects);
            }
        }
    }

    public void setSubjectDomains(Set<ServiceProductBasis> subjectDomains) {
        this.subjectDomains = subjectDomains;
    }

    public Asset getDepartmentHQ() {
        return departmentHQ;
    }

    public void setDepartmentHQ(Asset departmentHQ) {
        this.departmentHQ = departmentHQ;
    }

    public Set<Asset> getTeachingSpaces() {
        return teachingSpaces;
    }

    public void setTeachingSpaces(Set<Asset> teachingSpaces) {
        this.teachingSpaces = teachingSpaces;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public GroupLeader getDepartmentLeader() {
        return departmentLeader;
    }

    public void setDepartmentLeader(GroupLeader departmentLeader) {
        this.departmentLeader = departmentLeader;
    }

    @Override
    public String toString() {
        Set<Party> membersOfGroup = getMembersOfGroup();

        return "Department{" +
                "subjectDomains=" + subjectDomains +
                "Members=" + membersOfGroup+
                '}';
    }

}
