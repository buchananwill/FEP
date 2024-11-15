package com.futuredyme.Entities.Init;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "init_json_template_closure", schema = "public")
public class InitJsonTemplateClosure {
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

}