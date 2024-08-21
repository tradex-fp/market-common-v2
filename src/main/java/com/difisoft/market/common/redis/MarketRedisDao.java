package com.difisoft.market.common.redis;

import com.difisoft.market.common.constants.RedisConstant;
import com.difisoft.market.model.constant.MarketStatusType;
import com.difisoft.market.model.constant.MarketTypeEnum;
import com.difisoft.market.model.v2.db.*;
import com.difisoft.market.model.v2.redis.MarketSession;
import com.difisoft.redis.RedisDao;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

@Getter
@Service
public class MarketRedisDao {
    private final com.difisoft.redis.RedisDao redisDao;

    @Autowired
    public MarketRedisDao(com.difisoft.redis.RedisDao redisDao) {
        this.redisDao = redisDao;
    }

    public List<SymbolInfo> getAllSymbolInfo() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_SYMBOL_INFO, SymbolInfo.class);
    }

    public List<SymbolInfoOddLot> getAllSymbolInfoOddLot() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_SYMBOL_INFO_ODD_LOT, SymbolInfoOddLot.class);
    }

    public SymbolInfo getSymbolInfo(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_SYMBOL_INFO, code, SymbolInfo.class);
    }

    public SymbolInfoOddLot getSymbolInfoOddLot(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_SYMBOL_INFO_ODD_LOT, code, SymbolInfoOddLot.class);
    }

    public List<SymbolStatistic> getAllSymbolStatistic() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_SYMBOL_STATISTIC, SymbolStatistic.class);
    }

    public SymbolStatistic getSymbolStatistic(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_SYMBOL_STATISTIC, code, SymbolStatistic.class);
    }

    public List<ThemeStatistic> getAllThemeStatistic() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_THEME_STATISTIC, ThemeStatistic.class);
    }

    public ThemeStatistic getThemeStatistic(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_THEME_STATISTIC, code, ThemeStatistic.class);
    }

    public List<MarketStatus> getAllMarketStatus() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_MARKET_STATUS, MarketStatus.class);
    }

    public MarketStatus getMarketStatus(String exchange, MarketStatusType drOrEqtType) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_MARKET_STATUS, exchange + "_" + drOrEqtType, MarketStatus.class);
    }

    public MarketSession getMarketSession(MarketTypeEnum exchange, MarketStatusType drOrEqtType) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_MARKET_STATUS, exchange + "_" + drOrEqtType, MarketSession.class);
    }

    public List<MarketSession> getAllMarketSession() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_MARKET_STATUS, MarketSession.class);
    }

    public void delMarketStatus(MarketStatus marketStatus) {
        String key = marketStatus.getMarket() + "_" + marketStatus.getType();
        this.redisDao.hDel(RedisConstant.REDIS_KEY_MARKET_STATUS, key);
    }

    public void delMarketStatus(MarketSession marketSession) {
        String key = marketSession.getMarket() + "_" + marketSession.getType();
        this.redisDao.hDel(RedisConstant.REDIS_KEY_MARKET_STATUS, key);
    }

    public List<SymbolDaily> getAllSymbolDaily() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_SYMBOL_DAILY, SymbolDaily.class);
    }

    public List<ForeignerDaily> getAllForeignerDaily() {
        return this.redisDao.hGetAll(RedisConstant.REDIS_KEY_FOREIGNER_DAILY, ForeignerDaily.class);
    }

    public List<SymbolQuote> getAllSymbolQuote(String code) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + code, SymbolQuote.class);
    }

    public List<SymbolQuote> getAllSymbolQuoteWrong(String code) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_WRONG_ORDER + "_" + code, SymbolQuote.class);
    }

    public List<SymbolQuote> getAllSymbolQuote(String code, String partition) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + code + "_" + partition, SymbolQuote.class);
    }

    public Long symbolQuoteSize(String code) {
        return this.redisDao.listSize(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + code);
    }

    public List<BidOffer> getAllBidOffer(String code) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER + "_" + code, BidOffer.class);
    }

    public Long symbolBidOfferSize(String code) {
        return this.redisDao.listSize(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER + "_" + code);
    }

    public List<SymbolQuoteMinute> getAllSymbolQuoteMinute(String code) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_" + code, SymbolQuoteMinute.class);
    }


    public Long symbolQuoteMinuteSize(String code) {
        return this.redisDao.listSize(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_" + code);
    }

    public List<Advertised> getAllAdvertised(String marketType) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_ADVERTISED + "_" + marketType, Advertised.class);
    }


    public Long symbolAdvertisedSize(String code) {
        return this.redisDao.listSize(RedisConstant.REDIS_KEY_ADVERTISED + "_" + code);
    }

    public List<DealNotice> getAllDealNotice(String marketType) {
        return this.redisDao.listAll(RedisConstant.REDIS_KEY_DEAL_NOTICE + "_" + marketType, DealNotice.class);
    }

    public SymbolStatistic getStatistic(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_SYMBOL_STATISTIC, code, SymbolStatistic.class);
    }

    public void setStatistic(String code, SymbolStatistic symbolStatistic) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_STATISTIC, code, symbolStatistic);
    }

    public void setThemeStatistic(String code, ThemeStatistic themeStatistic) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_THEME_STATISTIC, code, themeStatistic);
    }

    public SymbolDaily getSymbolDaily(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_SYMBOL_DAILY, code, SymbolDaily.class);
    }

    public ForeignerDaily getForeignerDaily(String code) {
        return this.redisDao.hGet(RedisConstant.REDIS_KEY_FOREIGNER_DAILY, code, ForeignerDaily.class);
    }

    public SymbolQuoteMinute popSymbolQuoteMinute(String code) {
        return this.redisDao.leftPop(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_" + code, SymbolQuoteMinute.class);
    }

    public void setSymbolInfo(SymbolInfo symbolInfo) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_INFO, symbolInfo.getCode(), symbolInfo);
    }

    public void setSymbolStatistic(SymbolStatistic symbolStatistic) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_STATISTIC, symbolStatistic.getCode(), symbolStatistic);
    }

    public void setSymbolInfoOddLot(SymbolInfoOddLot symbolInfo) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_INFO_ODD_LOT, symbolInfo.getCode(), symbolInfo);
    }

    public void setSymbolInfoOddLot(SymbolInfo symbolInfo) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_INFO_ODD_LOT, symbolInfo.getCode(), symbolInfo);
    }

    public void setSymbolDaily(SymbolDaily symbolDaily) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_DAILY, symbolDaily.getCode(), symbolDaily);
    }

    public void setForeignerDaily(ForeignerDaily foreignerDaily) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_FOREIGNER_DAILY, foreignerDaily.getCode(), foreignerDaily);
    }

    public void addSymbolQuoteMinute(SymbolQuoteMinute symbolQuoteMinute) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_" + symbolQuoteMinute.getCode(),
                symbolQuoteMinute);
    }

    public void addSymbolQuoteMinutes(SymbolQuoteMinute... symbolQuoteMinutes) {
        if (symbolQuoteMinutes.length == 0) {
            return;
        }
        SymbolQuoteMinute first = symbolQuoteMinutes[0];
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_" + first.getCode(),
                symbolQuoteMinutes);
    }

    public void addSymbolQuoteMinutes(Collection<SymbolQuoteMinute> symbolQuoteMinutes) {
        if (symbolQuoteMinutes.isEmpty()) {
            return;
        }
        symbolQuoteMinutes.forEach(this::addSymbolQuoteMinute);
    }

    public void addSymbolQuote(SymbolQuote symbolQuote) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + symbolQuote.getCode(), symbolQuote);
    }

    public void replaceSymbolQuotes(String code, Collection<SymbolQuote> symbolQuotes) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE, code);
        this.addSymbolQuotes(symbolQuotes);
    }

    public void addSymbolQuote(SymbolQuote symbolQuote, String partition) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + symbolQuote.getCode() + "_" + partition, symbolQuote);
    }

    public void remakePartition(SortedSet<SymbolQuote> symbolQuotes, String code, String partition) {
        String key = RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + code + "_" + partition;
        this.redisDao.deleteAKey(key);
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE, code + "_" + partition, symbolQuotes);
    }

    public void moveDefaultToAPartition(SortedSet<SymbolQuote> symbolQuotes, String code, String partition) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE, code + "_" + partition, symbolQuotes);
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + code);
    }

    public void moveKeyDefaultToAPartition(String code, String partition) {
        String oldKey = RedisDao.combineKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE, code);
        String newKey = RedisDao.combineKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE, RedisDao.combineKey(code, partition));
        this.redisDao.renameKey(oldKey, newKey);
    }

    public void removeWrongOrderQuote(String code) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_WRONG_ORDER, code);
    }

    public ListQuoteMeta getQuoteMeta(String code) {
        return this.redisDao.get(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_META, code, ListQuoteMeta.class);
    }

    public void saveQuoteMeta(String code, ListQuoteMeta meta) {
        try {
            this.redisDao.set(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_META, code, meta);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public void addSymbolQuotes(SymbolQuote... symbolQuotes) {
        if (symbolQuotes.length == 0) {
            return;
        }
        SymbolQuote first = symbolQuotes[0];
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + first.getCode(), symbolQuotes);
    }

    public void addSymbolQuotes(Collection<SymbolQuote> symbolQuotes) {
        if (symbolQuotes.isEmpty()) {
            return;
        }
        symbolQuotes.forEach(this::addSymbolQuote);
    }

    public void addSymbolQuoteWrongOrder(SymbolQuote symbolQuote) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_WRONG_ORDER + "_" + symbolQuote.getCode(),
                symbolQuote);
    }

    public void addSymbolQuoteWrongOrders(SymbolQuote... symbolQuotes) {
        if (symbolQuotes.length == 0) {
            return;
        }
        SymbolQuote first = symbolQuotes[0];
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_WRONG_ORDER + "_" + first.getCode(),
                symbolQuotes);
    }

    public void addSymbolQuoteWrongOrders(Collection<SymbolQuote> symbolQuotes) {
        if (symbolQuotes.isEmpty()) {
            return;
        }
        symbolQuotes.forEach(this::addSymbolQuoteWrongOrder);
    }

    public void setCurrentQuoteMinute(SymbolQuoteMinute quoteMinute) throws JsonProcessingException {
        this.redisDao.set(RedisConstant.REDIS_KEY_SYMBOL_CURRENT_MINUTE + "_" + quoteMinute.getCode(), quoteMinute);
    }

    public void addCodeToQuoteMinuteRecover(String code, Long ttl) {
        try {
            this.redisDao.set(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE_RECOVER, code, "1", ttl == null ? 21600000 : ttl); // 6h
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public void removeCodeToQuoteMinuteRecover(String code) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE_RECOVER, code);
    }

    public boolean isHasQuoteRecover(String code) {
        String data = this.redisDao.get(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE_RECOVER, code, String.class);
        return data != null && !data.isEmpty();
    }

    public void addBidOffer(BidOffer bidOffer) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER + "_" + bidOffer.getCode(), bidOffer);
    }

    public void addBidOffers(BidOffer... bidOffers) {
        if (bidOffers.length == 0) {
            return;
        }
        BidOffer first = bidOffers[0];
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER + "_" + first.getCode(), bidOffers);
    }

    public void addBidOfferOddLot(BidOfferOddLot bidOffer) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER_ODD_LOT + "_" + bidOffer.getCode(), bidOffer);
    }

    public void addBidOfferOddLots(BidOfferOddLot... bidOffers) {
        if (bidOffers.length == 0) {
            return;
        }
        BidOfferOddLot first = bidOffers[0];
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER_ODD_LOT + "_" + first.getCode(), bidOffers);
    }

    public void addDealNotice(DealNotice dealNotice) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_DEAL_NOTICE + "_" + dealNotice.getCode(), dealNotice);
    }

    public void addDealNotices(DealNotice... dealNotices) {
        if (dealNotices.length == 0) {
            return;
        }
        DealNotice first = dealNotices[0];
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_DEAL_NOTICE + "_" + first.getCode(), dealNotices);
    }

    public void addAdvertised(Advertised advertised) {
        this.redisDao.leftPush(RedisConstant.REDIS_KEY_ADVERTISED + "_" + advertised.getMarketType(), advertised);
    }

    public void setMarketStatus(MarketStatus marketStatus) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_MARKET_STATUS, marketStatus.getId(), marketStatus);
    }

    public void setMarketStatus(MarketSession marketSession) {
        this.redisDao.saveToMap(RedisConstant.REDIS_KEY_MARKET_STATUS, marketSession.getId(), marketSession);
    }

    public void clearSymbolInfo() {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_INFO);
    }

    public void clearSymbolInfoOddLot() {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_INFO_ODD_LOT);
    }

    public void clearSymbolDaily() {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_DAILY);
    }

    public void clearForeignerDaily() {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_FOREIGNER_DAILY);
    }

    public void clearSymbolQuote(String symbol) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_" + symbol);
    }

    public Set<String> clearAllSymbolQuote() {
        Set<String> keys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_SYMBOL_QUOTE + "_*");
        this.redisDao.deleteAllKey(keys);
        return keys;
    }

    public Set<String> clearAllSymbolQuoteMeta() {
        Set<String> metaKeys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_META + "_*");
        this.redisDao.deleteAllKey(metaKeys);
        return metaKeys;
    }

    public Set<String> clearAllSymbolQuoteWrongOrder() {
        Set<String> metaKeys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_WRONG_ORDER + "_*");
        this.redisDao.deleteAllKey(metaKeys);
        return metaKeys;
    }

    public Set<String> clearAllSymbolQuoteRecoverMinute() {
        Set<String> metaKeys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE_RECOVER + "_*");
        this.redisDao.deleteAllKey(metaKeys);
        return metaKeys;
    }

    public void clearSymbolQuote(String symbol, String partition) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE, RedisDao.combineKey(symbol, partition));
    }

    public void clearSymbolQuoteMeta(String symbol) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_META, symbol);
    }

    public void clearDealNotice(String marketType) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_DEAL_NOTICE + "_" + marketType);
    }

    public Set<String> clearAllDealNotice() {
        Set<String> keys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_DEAL_NOTICE + "_*");
        this.redisDao.deleteAllKey(keys);
        return keys;
    }

    public void clearAdvertised(String marketType) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_ADVERTISED + "_" + marketType);
    }

    public Set<String> clearAllAdvertised() {
        Set<String> keys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_ADVERTISED + "_*");
        this.redisDao.deleteAllKey(keys);
        return keys;
    }

    public void clearSymbolQuoteMinute(String symbol) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_" + symbol);
    }

    public Set<String> clearAllQuoteMinute() {
        Set<String> keys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_SYMBOL_QUOTE_MINUTE + "_*");
        this.redisDao.deleteAllKey(keys);
        return keys;
    }

    public void clearBidOffer(String symbol) {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER + "_" + symbol);
    }

    public Set<String> clearAllBidOffer() {
        Set<String> keys = this.redisDao.getAllKeys(RedisConstant.REDIS_KEY_SYMBOL_BID_OFFER + "_*");
        this.redisDao.deleteAllKey(keys);
        return keys;
    }

    public void clearMarketStatistic() {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_STATISTIC);
    }

    public void clearThemeStatistic() {
        this.redisDao.deleteAKey(RedisConstant.REDIS_KEY_THEME_STATISTIC);
    }
}
