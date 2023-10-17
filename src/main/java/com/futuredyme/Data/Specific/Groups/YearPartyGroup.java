package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.GroupName;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import jakarta.persistence.*;

@Entity
public class YearPartyGroup extends PartyGroup {
    public YearPartyGroup() {
    }

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "academic_level_id")
    private AcademicLevel academicLevel;

    private Integer electiveCarouselLength;

    public AcademicLevel getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(AcademicLevel academicLevel) {
        this.academicLevel = academicLevel;
        this.setGroupName(new GroupName("Year " + academicLevel.getAcademicLevelId()));
    }

    public Integer getElectiveCarouselLength() {
        return electiveCarouselLength;
    }

    public void setElectiveCarouselLength(Integer electiveCarouselLength) {
        this.electiveCarouselLength = electiveCarouselLength;
    }
}
