package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.SymbolPrevious;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SymbolPreviousRepository extends MongoRepository<SymbolPrevious, String> {
}
