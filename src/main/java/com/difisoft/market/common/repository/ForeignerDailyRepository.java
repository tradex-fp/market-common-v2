package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.ForeignerDaily;
import com.difisoft.model.utils.DateUtils;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ForeignerDailyRepository extends JpaRepository<ForeignerDaily, String> {

    @Query("SELECT f FROM ForeignerDaily f WHERE f.date >= ?1 AND f.date <= ?2")
    List<ForeignerDaily> findByDateRange(Date startOfDate, Date endOfDate);

    default List<ForeignerDaily> findByDate(Date date) {
        return findByDateRange(DateUtils.getStartOfDate(date), DateUtils.getEndOfDate(date));
    }
}
