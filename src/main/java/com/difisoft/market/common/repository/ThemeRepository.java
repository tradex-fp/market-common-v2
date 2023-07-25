package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.Theme;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ThemeRepository extends MongoRepository<Theme, String> {
}
