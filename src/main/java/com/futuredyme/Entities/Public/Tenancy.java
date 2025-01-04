package com.futuredyme.Entities.Public;

import com.futuredyme.Entities.Auth.User;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.jetbrains.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.Optional;

@Getter
@Setter
@Entity
@Table(name = "tenancy", schema = "public")
public class Tenancy {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tenancy_id_seq_gen")
    @SequenceGenerator(name = "tenancy_id_seq_gen", sequenceName = "public.tenancy_id_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "created_at")
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Size(max = 63)
    @Column(name = "schema_name", length = 63)
    private String schemaName;

    @Column(name = "active")
    private Boolean active;

    @NotNull
    @JoinColumn(name = "email", nullable = false)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "init_json_template_baseline")
    private InitJsonTemplate initJsonTemplateBaseline;

    @ManyToOne
    @JoinColumn(name = "target_init_json_template")
    private InitJsonTemplate targetInitJsonTemplate;

    @Nullable
    public Long getBaselineId() {
        return Optional.ofNullable(getInitJsonTemplateBaseline()).map(LongIdentifiable::getId).orElse(null);
    }

    @Nullable
    public Long getTargetId() {
        return Optional.ofNullable(getTargetInitJsonTemplate()).map(LongIdentifiable::getId).orElse(null);

    }
}