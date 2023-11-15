package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class ServiceProduct {

        private String name;

        @Id
        @ManyToOne
        private ProviderPartyRole serviceProductProvider;

        @Id
        @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
        private ServiceProductType serviceProductType;

        public ServiceProduct() {
        }

        public ServiceProduct(String name, ServiceProductType serviceProductType) {
            this.name = name;
            this.serviceProductType = serviceProductType;
        }

        public ServiceProduct(String name) {
            this.name = name;
        }





        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public ServiceProductType getServiceProductType() {
            return serviceProductType;
        }

        public void setServiceProductType(ServiceProductType serviceProductType) {
            this.serviceProductType = serviceProductType;
        }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProduct that)) return false;
        return Objects.equals(serviceProductProvider, that.getServiceProductProvider()) && Objects.equals(serviceProductType, that.getServiceProductType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProductProvider, serviceProductType);
    }

    @Override
        public String toString() {
            return "ServiceProduct{" +
                    serviceProductType +
                    ": '" + name + "'" +
                    '}';
        }

    public ProviderPartyRole getServiceProductProvider() {
        return serviceProductProvider;
    }

    public void setServiceProductProvider(ProviderPartyRole serviceProductProvider) {
        this.serviceProductProvider = serviceProductProvider;
    }
}
