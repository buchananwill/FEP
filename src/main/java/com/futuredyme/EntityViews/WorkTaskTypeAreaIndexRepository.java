package com.futuredyme.EntityViews;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface WorkTaskTypeAreaIndexRepository extends EntityGraphJpaRepository<WorkTaskTypeAreaIndex, Long>, JpaSpecificationExecutor<WorkTaskTypeAreaIndex> {
  @Query("""
            SELECT MAX(wttai.workTaskTypeIndex)
            from WorkTaskTypeAreaIndex wttai
            """)
  Integer findMaxIndex();

  @Query("select max(w.assetClassificationSetId) from WorkTaskTypeAreaIndex w")
  Integer findMaxAssetClassificationId();

  @Query("select max(w.providerClassificationSetId) from WorkTaskTypeAreaIndex w")
  Integer findMaxProviderClassificationId();
}