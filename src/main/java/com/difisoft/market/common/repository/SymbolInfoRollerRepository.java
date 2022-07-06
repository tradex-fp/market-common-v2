package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.SymbolInfoRoller;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SymbolInfoRollerRepository extends MongoRepository<SymbolInfoRoller, String> {

}
