package com.difisoft.market.common.repository;

import com.difisoft.market.model.constant.SymbolTypeEnum;
import com.difisoft.market.model.v2.db.SymbolInfo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.stream.Stream;

@Repository
public interface SymbolInfoRepository extends MongoRepository<SymbolInfo, String> {
    Stream<SymbolInfo> findByTypeAndMarketType(SymbolTypeEnum type, String marketType);
}
