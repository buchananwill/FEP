package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InitJsonTemplateRepository extends EntityGraphJpaRepository<InitJsonTemplate, Long>, JpaSpecificationExecutor<InitJsonTemplate> {

    @EntityGraph(value = InitJsonTemplate.INIT_JSON_TEMPLATE_GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    @Query("""
SELECT ijt FROM InitJsonTemplate ijt 
JOIN InitJsonTemplateClosure ijtc on ijt = ijtc.parent 
JOIN InitJsonTemplate ijt_child on ijtc.child = ijt_child 
WHERE ijtc.child.id = :templateId
ORDER BY ijtc.depth DESC  
""")
    List<InitJsonTemplate> findPathwayByTemplateId(Long templateId);

    InitJsonTemplate findByName(String name);

    @Query("select i.name from InitJsonTemplate i where i.id = :id")
    String findInitJsonTemplateNameById(Long id);
}