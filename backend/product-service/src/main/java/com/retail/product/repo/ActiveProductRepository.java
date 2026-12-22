package com.retail.product.repo;

import com.retail.product.domain.ActiveProduct;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActiveProductRepository extends JpaRepository<ActiveProduct, String>, JpaSpecificationExecutor<ActiveProduct> {
  @Modifying
  @Query("delete from ActiveProduct p where p.id in :ids")
  void deleteAllByIdIn(@Param("ids") List<String> ids);
}
