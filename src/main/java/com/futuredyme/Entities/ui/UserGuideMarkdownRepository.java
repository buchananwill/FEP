package com.futuredyme.Entities.ui;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserGuideMarkdownRepository extends EntityGraphJpaRepository<UserGuideMarkdown, Long>, JpaSpecificationExecutor<UserGuideMarkdown> {

    @EntityGraph(value = "UserGuideMarkdown.graph", type = EntityGraph.EntityGraphType.LOAD)
    @Query(value = """
from UserGuideMarkdown ugm where ugm not in (
from UserGuideMarkdown ugmChild join UserGuideMarkdownClosure ugmc on ugmc.child = ugmChild where ugmc.depth > 0 
) 
""")
    @Override
    List<UserGuideMarkdown> findAll();
}