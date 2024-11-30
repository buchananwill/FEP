package com.futuredyme.EntityViews;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface WorkTaskTypeAreaRankRepository extends EntityGraphJpaRepository<WorkTaskTypeAreaRank, Long>, JpaSpecificationExecutor<WorkTaskTypeAreaRank> {
  @Query("""
            SELECT MAX(wttai.workTaskTypeRank)
            from WorkTaskTypeAreaRank wttai
            """)
  Integer findMaxIndex();

  @Query("select max(w.assetClassificationRank) from WorkTaskTypeAreaRank w")
  Integer findMaxAssetClassificationId();

  @Query("select max(w.providerClassificationRank) from WorkTaskTypeAreaRank w")
  Integer findMaxProviderClassificationId();
}