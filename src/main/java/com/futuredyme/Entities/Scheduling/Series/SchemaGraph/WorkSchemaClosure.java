package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Party.Organization.Organization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes.*;

@Entity
@Table(name = "work_schema_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_schema_closure", columnNames = {"parent_id", "child_id"}),
        @UniqueConstraint(name = "uc_work_schema_closure_depth", columnNames = {"depth", "child_id"})
})
@Audited
public class WorkSchemaClosure implements Closure<WorkSchemaNode, WorkSchemaClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private WorkSchemaNode parent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private WorkSchemaNode child;

    protected WorkSchemaClosure() {
    }

    public WorkSchemaClosure(WorkSchemaNode parent, WorkSchemaNode child) {
        this.parent = parent;
        this.child = child;
    }

    public static boolean validateHierarchy(WorkSchemaNode parent, WorkSchemaNode child) {
        if (parent.equals(child)) return true;
        WorkSchemaNodeTypes childResolutionMode = child.getResolutionMode();
        boolean typeValidation = parent.getPermittedChildTypes().contains(childResolutionMode); // TODO there is a clash going on here related to nodes changing type...
        if (!typeValidation) return false;

        // Explicit CarouselGroup and Carousel entities are only allowed to attach to their own explicit children.
        CarouselGroup carouselGroup = parent.getCarouselGroup();
        if (carouselGroup != null) {
            Carousel carousel = child.getCarousel();
            return carousel != null && carousel.getCarouselGroup().equals(carouselGroup);
        }
        Carousel carousel = parent.getCarousel();
        if (carousel != null) {
            CarouselOption carouselOption = child.getCarouselOption();
            return carouselOption != null && carouselOption.getCarousel().equals(carousel);
        }
        return true;
    }

    @Override
    public WorkSchemaNode getChild() {
        return child;
    }

    @Override
    public void setChild(WorkSchemaNode child) {
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return weighting;
    }

    @Override
    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    @Override
    public void setDepth(Integer depth) {
        // Direct relationships must be validated.
         if (depth.equals(1) && !validateHierarchy(parent, child)) {
             throw new IllegalArgumentException(String.format("Hierarchy of %s above %s not permitted.", parent.getResolutionMode(), child.getResolutionMode()));
         };
        this.depth = depth;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkSchemaClosure that)) return false;
        if (Objects.nonNull(this.getId()) && Objects.nonNull(that.getId()))return Objects.equals(getId(), that.getId());
        else return Objects.equals(getParent(), that.getParent()) && Objects.equals(getChild(), that.getChild());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getParent(), getChild());
    }

    @Override
    public WorkSchemaNode getParent() {
        return parent;
    }

    @Override
    public void setParent(WorkSchemaNode parent) {
        this.parent = parent;
    }

    @Override
    public List<WorkSchemaNode> getNodes() {
        return List.of(parent, child);
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }



}
