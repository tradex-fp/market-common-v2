package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.SymbolInfoOddLot;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SymbolInfoOddLotRepository extends MongoRepository<SymbolInfoOddLot, String> {
}
