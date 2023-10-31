package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class ProviderRoleType extends AbstractPartyRoleType<ProviderRoleType> {

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceProductCategory serviceProviderCategory;

    public ProviderRoleType(String teacherRoleTypeName) {
        super();
        this.setName(teacherRoleTypeName);
    }

    public ProviderRoleType() {
    }

    public ServiceProductCategory getServiceProviderCategory() {
        return serviceProviderCategory;
    }

    public void setServiceProviderCategory(ServiceProductCategory serviceProviderCategory) {
        this.serviceProviderCategory = serviceProviderCategory;
    }

}
