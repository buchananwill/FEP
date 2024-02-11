package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;

@Entity
@Table(name = "product_component_attachent_dependency")
public class ProductComponentAttachmentDependency  {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}