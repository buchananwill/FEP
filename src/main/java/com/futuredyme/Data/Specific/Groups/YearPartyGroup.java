package com.futuredyme.Data.Specific.Groups;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.GroupName;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import jakarta.persistence.*;

@Entity
public class YearPartyGroup extends PartyGroup {
    public YearPartyGroup() {
    }

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_product_group_id")
    private ServiceProductGroup serviceProductGroup;

    private Integer electiveCarouselLength;

    public ServiceProductGroup getAcademicLevel() {
        return serviceProductGroup;
    }

    public void setAcademicLevel(ServiceProductGroup serviceProductGroup) {
        this.serviceProductGroup = serviceProductGroup;
        this.setGroupName(new GroupName("Year "));
    }

    public Integer getElectiveCarouselLength() {
        return electiveCarouselLength;
    }

    public void setElectiveCarouselLength(Integer electiveCarouselLength) {
        this.electiveCarouselLength = electiveCarouselLength;
    }
}
