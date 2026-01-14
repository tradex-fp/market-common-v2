package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.IndexStockList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IndexStockListRepository extends JpaRepository<IndexStockList, String> {

}
