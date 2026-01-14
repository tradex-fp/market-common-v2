package com.difisoft.market.common.repository;

import com.difisoft.market.model.v2.db.SymbolDaily;
import com.difisoft.model.utils.DateUtils;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Repository
public interface SymbolDailyRepository extends JpaRepository<SymbolDaily, String> {
    @Query("SELECT s FROM SymbolDaily s WHERE s.date >= ?1 AND s.date <= ?2")
    List<SymbolDaily> findByDateRange(Date startOfDate, Date endOfDate);
    
    List<SymbolDaily> findByDateGreaterThanOrderByCodeAscDateDesc(Date startOfDate);

    default List<SymbolDaily> findByDate(Date date) {
        return findByDateRange(DateUtils.getStartOfDate(date), DateUtils.getEndOfDate(date));
    }

    @Query("SELECT s FROM SymbolDaily s WHERE s.code IN ?1 AND s.last > 0 AND s.date <= ?2 ORDER BY s.date ASC")
    List<SymbolDaily> findAllByCodeAndLastAndDate(List<String> ids, LocalDate date);
}
