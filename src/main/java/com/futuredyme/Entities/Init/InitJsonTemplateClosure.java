package com.futuredyme.Entities.Init;

import com.futuredyme.Entities.Closures.Closure;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "init_json_template_closure", schema = "public")
public class InitJsonTemplateClosure implements Closure<InitJsonTemplate, InitJsonTemplateClosure> {
    @Id
    @ColumnDefault("nextval('init_json_template_closure_id_seq'::regclass)")
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private InitJsonTemplate parent;

    @Column(name = "depth")
    private Integer depth;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private InitJsonTemplate child;

    public InitJsonTemplateClosure() {
    }

    public InitJsonTemplateClosure(InitJsonTemplate parent, InitJsonTemplate child) {
        this.parent = parent;
        this.child = child;
    }

    @Override
    public void setWeighting(Float weighting) {

    }

    @Override
    public Float getWeighting() {
        return 1f;
    }

    @Override
    public List<InitJsonTemplate> getNodes() {
        return List.of(parent, child);
    }
}