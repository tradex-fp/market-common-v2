package com.difisoft.market.common.constants;

public interface RedisConstant {
    Integer DEFAULT_HIGHLIGHT_NUMBER = 1000;
    String REDIS_KEY_SYMBOL_INFO = "realtime_mapSymbolInfo";
    String REDIS_KEY_SYMBOL_INFO_ODD_LOT = "realtime_mapSymbolInfoOddLot";
    String REDIS_KEY_SYMBOL_CURRENT_MINUTE = "realtime_currentQuoteMinute";
    String REDIS_KEY_SYMBOL_DAILY = "realtime_mapSymbolDaily";
    String REDIS_KEY_FOREIGNER_DAILY = "realtime_mapForeignerDaily";
    String REDIS_KEY_SYMBOL_QUOTE = "realtime_listQuote";
    String REDIS_KEY_SYMBOL_QUOTE_META = "realtime_listQuoteMeta";
    String REDIS_KEY_SYMBOL_QUOTE_WRONG_ORDER = "realtime_listQuote_wrongOrder";
    String REDIS_KEY_SYMBOL_BID_OFFER = "realtime_listBidOffer";
    String REDIS_KEY_SYMBOL_QUOTE_MINUTE = "realtime_listQuoteMinute";
    String REDIS_KEY_SYMBOL_QUOTE_MINUTE_RECOVER = "realtime_quoteMinuteRecover";

    String REDIS_KEY_SYMBOL_BID_OFFER_ODD_LOT = "realtime_listBidOfferOddLot";
    String REDIS_KEY_DEAL_NOTICE = "realtime_listDealNotice";
    String REDIS_KEY_ADVERTISED = "realtime_listAdvertised";
    String REDIS_KEY_MARKET_STATUS = "realtime_mapMarketStatus";
    String REDIS_KEY_SYMBOL_STATISTIC = "realtime_mapSymbolStatistic";
    String REDIS_KEY_THEME_STATISTIC = "realtime_mapThemeStatistic";
}
