package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.Generic.Party.Role.Transactional.GroupLeader;
import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import com.futuredyme.Data.Generic.Party.Type.Party;
import com.futuredyme.Data.Generic.PhysicalAssets.Room;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Department extends GroupOfParties {

    private String departmentName;
    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<AcademicSubject> subjectDomains = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private GroupLeader departmentLeader = new GroupLeader();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Room departmentHQ = new Room();
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Room> teachingSpaces = new HashSet<>();

    public Department() {
    }

    public Set<AcademicSubject> getSubjectDomains() {
        return subjectDomains;
    }

    @PrePersist
    public void generateDepartmentName() {
        if (departmentName==null) {
            if (subjectDomains!=null && !subjectDomains.isEmpty()) {
                String concatAllSubjects = subjectDomains.stream().map(AcademicSubject::getSubjectName).reduce("", String::concat);
                setDepartmentName(concatAllSubjects);
            }
        }
    }

    public void setSubjectDomains(Set<AcademicSubject> subjectDomains) {
        this.subjectDomains = subjectDomains;
    }

    public Room getDepartmentHQ() {
        return departmentHQ;
    }

    public void setDepartmentHQ(Room departmentHQ) {
        this.departmentHQ = departmentHQ;
    }

    public Set<Room> getTeachingSpaces() {
        return teachingSpaces;
    }

    public void setTeachingSpaces(Set<Room> teachingSpaces) {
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
