package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.IndexList;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IndexListRepository extends MongoRepository<IndexList, String> {

}
