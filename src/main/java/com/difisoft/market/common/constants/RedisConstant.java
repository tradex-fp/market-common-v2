package com.difisoft.market.common.constants;

public interface RedisConstant {
    Integer DEFAULT_HIGHLIGHT_NUMBER = 1000;
    String REDIS_KEY_SYMBOL_INFO = "realtime_mapSymbolInfo";
    String REDIS_KEY_SYMBOL_DAILY = "realtime_mapSymbolDaily";
    String REDIS_KEY_FOREIGNER_DAILY = "realtime_mapForeignerDaily";
    String REDIS_KEY_SYMBOL_QUOTE = "realtime_listQuote";
    String REDIS_KEY_SYMBOL_BID_OFFER = "realtime_listBidOffer";
    String REDIS_KEY_SYMBOL_QUOTE_MINUTE = "realtime_listQuoteMinute";
}
