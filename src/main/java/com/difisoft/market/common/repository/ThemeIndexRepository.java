package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.ThemeIndex;
import com.difisoft.model.utils.DateUtils;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ThemeIndexRepository extends MongoRepository<ThemeIndex, String> {

    @Query("{'date': {$gte: ?0 , $lte: ?1}}")
    List<ThemeIndex> findByDateRange(Date startOfDate, Date endOfDate);

    default List<ThemeIndex> findByDate(Date date) {
        return findByDateRange(DateUtils.getStartOfDate(date), DateUtils.getEndOfDate(date));
    }
}
