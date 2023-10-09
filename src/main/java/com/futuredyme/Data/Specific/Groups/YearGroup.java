package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Generic.Party.Type.GroupName;
import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import jakarta.persistence.*;

@Entity
public class YearGroup extends GroupOfParties {
    public YearGroup() {
    }

    @OneToOne
    @JoinColumn(name = "academic_level_id")
    private AcademicLevel academicLevel;

    public AcademicLevel getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(AcademicLevel academicLevel) {
        this.academicLevel = academicLevel;
        this.setGroupName(new GroupName("Year " + academicLevel.getRank()));
    }

}
