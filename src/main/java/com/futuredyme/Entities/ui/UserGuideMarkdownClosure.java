package com.futuredyme.Entities.ui;

import com.futuredyme.Entities.Closures.Closure;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "user_guide_markdown_closure", schema = "public")
public class UserGuideMarkdownClosure implements Closure<UserGuideMarkdown, UserGuideMarkdownClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('user_guide_markdown_closure_id_seq'::regclass)")
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private UserGuideMarkdown parent;
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private UserGuideMarkdown child;
    @NotNull
    @Column(name = "depth", nullable = false)
    private Integer depth;

    /**
     * HIBERNATE
     * */
    protected UserGuideMarkdownClosure() {
    }

    public UserGuideMarkdownClosure(UserGuideMarkdown parent, UserGuideMarkdown child) {
        this.parent = parent;
        this.child = child;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getParent(), getChild());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserGuideMarkdownClosure that)) return false;
        if (id != null && that.getId() != null) return Objects.equals(getId(), that.getId());
        return Objects.equals(getParent(), that.getParent()) && Objects.equals(getChild(), that.getChild());
    }

    @Override
    public void setWeighting(Float weighting) {

    }

    @Override
    public Float getWeighting() {
        return 1f;
    }

    @Override
    public List<UserGuideMarkdown> getNodes() {
        return List.of(parent, child);
    }
}