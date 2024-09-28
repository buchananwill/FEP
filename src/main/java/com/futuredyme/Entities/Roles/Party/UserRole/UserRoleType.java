package com.futuredyme.Entities.Roles.Party.UserRole;

import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "user_role_type")
@Audited
public class UserRoleType implements TypeFor<UserRole, UserRoleType,UserRoleTypeDto>, ClosureNode<UserRoleType, UserRoleTypeClosure>, SelfSerializing<UserRoleType, UserRoleTypeDto, Long> {
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    @Transient
    private final ClosureManager<UserRoleType, UserRoleTypeClosure> closureManager = new ClosureManager<>(this, UserRoleTypeClosure::new);
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("closureAttributes.depth asc")
    private List<UserRoleTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("closureAttributes.depth asc")
    private List<UserRoleTypeClosure> closuresAsChild = new ArrayList<>();
    @Column(name = "name", nullable = false, unique = true)
    private String name;
    @OneToMany(mappedBy = "userRoleType", cascade = CascadeType.ALL)
    private Collection<UserRole> userRole = new ArrayList<>();

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    /**
     * Hibernate ONLY
     * */
    protected UserRoleType() {
    }

    public UserRoleType(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<UserRoleTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<UserRoleTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<UserRoleType, UserRoleTypeClosure> getClosureManager() {
        return closureManager;
    }

    public void setClosuresAsChild(List<UserRoleTypeClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<UserRoleTypeClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public Collection<UserRole> getEntities() {
        return null;
    }

    public Collection<UserRole> getUserRole() {
        return userRole;
    }

    public void setUserRole(Collection<UserRole> userRole) {
        this.userRole = userRole;
    }

    @Override
    public UserRoleTypeDto convertToDto() {
        return new UserRoleTypeDto(getId(), getName());
    }
}