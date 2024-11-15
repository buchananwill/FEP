package com.futuredyme.Entities.Init;

import com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init.InitDataTypeEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.repository.EntityGraph;

@NamedEntityGraph(
        name = InitJsonTemplate.INIT_JSON_TEMPLATE_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "content"),
                @NamedAttributeNode(value = "dataType", subgraph = "dataType.subgraph"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "dataType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@Getter
@Setter
@Entity
@Table(name = "init_json_template", schema = "public")
public class InitJsonTemplate {
    public static final String INIT_JSON_TEMPLATE_GRAPH = "InitJsonTemplate.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('init_json_template_id_seq'::regclass)")
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "name", nullable = false, length = Integer.MAX_VALUE)
    private String name;

    @NotNull
    @Column(name = "content", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private String content;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "data_type", nullable = false)
    private InitDataType dataType;


    public InitDataTypeEnum getDataTypeEnum() {
        return InitDataTypeEnum.fromName(dataType.getName());
    }
}