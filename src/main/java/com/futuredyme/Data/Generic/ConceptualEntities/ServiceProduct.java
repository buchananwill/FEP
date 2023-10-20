package com.futuredyme.Data.Generic.ConceptualEntities;


import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class ServiceProduct {

        @Id
        @GeneratedValue
        private Long serviceProductId;

        private String name;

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

        public Long getServiceProductId() {
            return serviceProductId;
        }

        public void setServiceProductId(Long serviceProductId) {
            this.serviceProductId = serviceProductId;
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
        public int hashCode() {
            return Objects.hash(serviceProductId);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ServiceProduct serviceProduct)) return false;
            return Objects.equals(serviceProductId, serviceProduct.serviceProductId);
        }

        @Override
        public String toString() {
            return "ServiceProduct{" +
                    serviceProductType +
                    ": '" + name + "'" +
                    '}';
        }
    
}
