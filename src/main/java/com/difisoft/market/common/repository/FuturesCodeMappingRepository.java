package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.FuturesCodeMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FuturesCodeMappingRepository extends JpaRepository<FuturesCodeMapping, String> {
}
