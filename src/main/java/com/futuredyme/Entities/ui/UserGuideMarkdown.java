package com.futuredyme.Entities.ui;

import com.futuredyme.Dto.mapping.UserGuideMarkdownMapper;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@NamedEntityGraph(
        name = "UserGuideMarkdown.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "htmlId"),
                @NamedAttributeNode(value = "content"),
                @NamedAttributeNode(value = "blockPosition"),
                @NamedAttributeNode(value = "level"),
                @NamedAttributeNode(value = "closuresAsParent")
        }
)
@Getter
@Setter
@Entity
@Table(name = "user_guide_markdown", schema = "public")
public class UserGuideMarkdown implements ClosureNode<UserGuideMarkdown, UserGuideMarkdownClosure>, SelfSerializing<UserGuideMarkdown, UserGuideMarkdownDto, Long> {

    @Transient
    private final ClosureManager<UserGuideMarkdown, UserGuideMarkdownClosure> closureManager = new ClosureManager<>(this, UserGuideMarkdownClosure::new);
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('user_guide_markdown_id_seq'::regclass)")
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "html_id", length = Integer.MAX_VALUE, nullable = false)
    private String htmlId;
    @Column(name = "content", length = Integer.MAX_VALUE)
    private String content = null;
    @Column(name = "block_position", nullable = false)
    private Integer blockPosition;
    @Column(name = "level")
    private Integer level = 1;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<UserGuideMarkdownClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.REMOVE)
    private List<UserGuideMarkdownClosure> closuresAsChild = new ArrayList<>();

    /**
     * HIBERNATE
     * */
    public UserGuideMarkdown() {
    }

    public UserGuideMarkdown(String htmlId) {
        this.htmlId = htmlId;
        closureManager.addRecursiveRelationship();
    }

    @Override
    public ClosureManager<UserGuideMarkdown, UserGuideMarkdownClosure> getClosureManager() {
        return this.closureManager;
    }



    @Override
    public UserGuideMarkdownDto convertToDto() {
        return MapperProvider.getMapper(UserGuideMarkdownMapper.class).toDto(this);
    }
}