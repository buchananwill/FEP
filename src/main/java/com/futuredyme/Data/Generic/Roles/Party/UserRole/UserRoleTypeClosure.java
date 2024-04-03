package com.futuredyme.Data.Generic.Roles.Party.UserRole;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ClosureAttributes;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;

@Entity
@Table(name = "user_role_type_closure")
@Audited
public class UserRoleTypeClosure implements Closure<UserRoleType, UserRoleTypeClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private UserRoleType parent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private UserRoleType child;

    @Embedded
    private ClosureAttributes closureAttributes = new ClosureAttributes();

    public UserRoleTypeClosure(UserRoleType parent, UserRoleType child) {
        this.parent = parent;
        this.child = child;
    }

    public UserRoleType getChild() {
        return child;
    }

    @Override
    public void setWeighting(Float weighting) {
        closureAttributes.setWeighting(weighting);
    }

    public void setChild(UserRoleType child) {
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return closureAttributes.getDepth();
    }

    @Override
    public Float getWeighting() {
        return closureAttributes.getWeighting();
    }

    protected UserRoleTypeClosure() {
    }

    @Override
    public void setDepth(Integer depth) {
        closureAttributes.setDepth(depth);
    }

    public UserRoleType getParent() {
        return parent;
    }

    public void setParent(UserRoleType parent) {
        this.parent = parent;
    }

    @Override
    public List<UserRoleType> getNodes() {
        return null;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}