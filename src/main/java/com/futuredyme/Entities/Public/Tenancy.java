package com.futuredyme.Entities.Public;

import com.futuredyme.Entities.Auth.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "tenancy")
public class Tenancy {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tenancy_id_gen")
    @SequenceGenerator(name = "tenancy_id_gen", sequenceName = "tenancy_id_seq")
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Size(max = 63)
    @Column(name = "schema_name", length = 63)
    private String schemaName;

    @Column(name = "active")
    private Boolean active;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}