package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.SymbolInfoOddLot;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SymbolInfoOddLotRepository extends JpaRepository<SymbolInfoOddLot, String> {
}
