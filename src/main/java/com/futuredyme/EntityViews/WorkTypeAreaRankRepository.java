package com.futuredyme.EntityViews;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface WorkTypeAreaRankRepository extends EntityGraphJpaRepository<WorkTypeAreaRank, Long>, JpaSpecificationExecutor<WorkTypeAreaRank> {
  @Query("""
            SELECT MAX(wttai.workTypeRank)
            from WorkTypeAreaRank wttai
            """)
  Integer findMaxIndex();

  @Query("select max(w.assetClassificationRank) from WorkTypeAreaRank w")
  Integer findMaxAssetClassificationId();

  @Query("select max(w.providerClassificationRank) from WorkTypeAreaRank w")
  Integer findMaxProviderClassificationId();
}