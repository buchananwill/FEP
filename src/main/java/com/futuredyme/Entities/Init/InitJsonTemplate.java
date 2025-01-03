package com.futuredyme.Entities.Init;

import com.futuredyme.Dto.InitJsonTemplateDto;
import com.futuredyme.Dto.mapping.InitJsonTemplateMapper;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init.InitDataTypeEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@NamedEntityGraph(
        name = InitJsonTemplate.INIT_JSON_TEMPLATE_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "content"),
                @NamedAttributeNode(value = "dataType", subgraph = "dataType.subgraph"),
                @NamedAttributeNode(value = "closuresAsParent")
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
public class InitJsonTemplate implements ClosureNode<InitJsonTemplate, InitJsonTemplateClosure>, SelfSerializing<InitJsonTemplate, InitJsonTemplateDto, Long>{

    public static final String INIT_JSON_TEMPLATE_GRAPH = "InitJsonTemplate.graph";
    @Transient
    private final ClosureManager<InitJsonTemplate, InitJsonTemplateClosure> closureManager = new ClosureManager<>(this, InitJsonTemplateClosure::new).setShortestPath(false);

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

    @OneToMany(mappedBy = "child", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<InitJsonTemplateClosure> closuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<InitJsonTemplateClosure> closuresAsParent = new ArrayList<>();

    /**
     * HIBERNATE
     * */
    public InitJsonTemplate() {
    }

    public InitJsonTemplate(String name, String content) {
        this.name = name;
        this.content = content;
        closureManager.addRecursiveRelationship();
    }



    @Override
    public List<InitJsonTemplateClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<InitJsonTemplateClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    public InitDataTypeEnum getDataTypeEnum() {
        return InitDataTypeEnum.fromName(dataType.getName());
    }

    @Override
    public InitJsonTemplateDto convertToDto() {
        return MapperProvider.getMapper(InitJsonTemplateMapper.class).toDto(this);
    }
}