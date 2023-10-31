package com.futuredyme.Data.Generic.PhysicalEntities.Relationships;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProduct;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import jakarta.persistence.Entity;

@Entity
public class ServiceProductManagement extends HierarchicalRelationship<ServiceProductCategory>{
}
