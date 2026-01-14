package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.ThemeIndex;
import com.difisoft.model.utils.DateUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ThemeIndexRepository extends JpaRepository<ThemeIndex, String> {

    @Query("SELECT t FROM ThemeIndex t WHERE t.date >= ?1 AND t.date <= ?2")
    List<ThemeIndex> findByDateRange(Date startOfDate, Date endOfDate);

    default List<ThemeIndex> findByDate(Date date) {
        return findByDateRange(DateUtils.getStartOfDate(date), DateUtils.getEndOfDate(date));
    }
}
