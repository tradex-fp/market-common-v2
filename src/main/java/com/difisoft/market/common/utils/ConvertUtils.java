package com.difisoft.market.common.utils;

import com.difisoft.market.model.constant.SymbolTypeEnum;
import com.difisoft.market.model.v2.db.*;
import com.difisoft.market.model.v2.realtime.*;
import com.difisoft.model.utils.DefaultUtils;
import com.difisoft.model.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.BiFunction;

public class ConvertUtils {
    private static final Logger log = LoggerFactory.getLogger(ConvertUtils.class);

    public static void updateByQuote(ForeignerDaily fDaily, SymbolQuote symbolQuote) {
        fDaily.setForeignerBuyVolume(symbolQuote.getForeignerBuyVolume());
        fDaily.setForeignerSellVolume(symbolQuote.getForeignerSellVolume());
        fDaily.setForeignerTotalRoom(symbolQuote.getForeignerTotalRoom());
        fDaily.setForeignerCurrentRoom(symbolQuote.getForeignerCurrentRoom());
        fDaily.setForeignerHoldVolume(symbolQuote.getHoldVolume());
        fDaily.setForeignerHoldRatio(symbolQuote.getHoldRatio());
        fDaily.setForeignerBuyAbleRatio(symbolQuote.getBuyAbleRatio());
        fDaily.setForeignerBuyValue(symbolQuote.getForeignerMatchBuyValue());
        fDaily.setForeignerSellValue(symbolQuote.getForeignerMatchSellValue());
        fDaily.setUpdatedAt(new Date());
    }

    public static void updateByExtraQuote(ForeignerDaily fDaily, SymbolInfo extraQuote) {
        if (extraQuote.getTradingVolume() == null) {
            // extra 2: HOSE_TR + extra 3: HOSE_PO
            if (extraQuote.getForeignerBuyVolume() != null) {
                fDaily.setForeignerBuyVolume(extraQuote.getForeignerBuyVolume());
            }
            if (extraQuote.getForeignerSellVolume() != null) {
                fDaily.setForeignerSellVolume(extraQuote.getForeignerSellVolume());
            }
            if (extraQuote.getForeignerTotalRoom() != null) {
                fDaily.setForeignerTotalRoom(extraQuote.getForeignerTotalRoom());
            }
            if (extraQuote.getForeignerCurrentRoom() != null) {
                fDaily.setForeignerCurrentRoom(extraQuote.getForeignerCurrentRoom());
            }
        }
    }

    public static void updateByBidOfferOddLot(SymbolInfo info, BidOfferOddLot bidOffer) {
        info.setUpdatedBy(bidOffer.getClass().getSimpleName());
        info.setUpdatedAt(new Date());
        info.setOddlotBidOfferList(bidOffer.getBidOfferList());
    }

    public static void updateByBidOffer(SymbolInfo info, BidOffer bidOffer) {
        info.setUpdatedBy(bidOffer.getClass().getSimpleName());
        info.setBidAskSequence(info.getBidAskSequence() == null ? 1 : (info.getBidAskSequence() + 1));
        info.setUpdatedAt(new Date());

        info.setExpectedPrice(bidOffer.getExpectedPrice());
        info.setExpectedChange(bidOffer.getExpectedChange());
        info.setExpectedRate(bidOffer.getExpectedRate());
        info.setExpectedVolume(bidOffer.getExpectedVolume());
        info.setTime(bidOffer.getTime());
        info.setSessions(bidOffer.getSession());
        info.setBidOfferList(bidOffer.getBidOfferList());

        info.setTotalOfferVolume(bidOffer.getTotalOfferVolume());
        info.setTotalBidVolume(bidOffer.getTotalBidVolume());
        info.setBidPrice(bidOffer.getBidPrice());
        info.setOfferPrice(bidOffer.getOfferPrice());
        info.setBidVolume(bidOffer.getBidVolume());
        info.setOfferVolume(bidOffer.getOfferVolume());
        info.setTotalBidCount(bidOffer.getTotalBidCount());
        info.setTotalOfferCount(bidOffer.getTotalOfferCount());
    }

    public static void updateByQuote(SymbolInfo info, SymbolQuote symbolQuote) {
        info.setUpdatedBy(symbolQuote.getClass().getSimpleName());
        info.setQuoteSequence(info.getQuoteSequence() == null ? 1 : (info.getQuoteSequence() + 1));
        info.setSessions(null);
        Double high = nonNull(info.getHigh(), symbolQuote.getHigh(), Math::max);
        Double low = nonNull(info.getLow(), symbolQuote.getLow(), Math::min);
        info.setHigh(high);
        info.setLow(low);
        if (symbolQuote.getOpen() == null && (info.getOpen() == null || info.getOpen() == 0.0)) {
            info.setOpen(symbolQuote.getLast());
        } else {
            info.setOpen(symbolQuote.getOpen());
        }
        info.setLast(symbolQuote.getLast());
        if (symbolQuote.getChange() == null || symbolQuote.getChange() == 0.0) {
            if (symbolQuote.getLast() != null && info.getReferencePrice() != null) {
                info.setChange(symbolQuote.getLast() - info.getReferencePrice());
            } else {
                info.setChange(0.0);
            }
        } else {
            info.setChange(symbolQuote.getChange());
        }
        if (symbolQuote.getRate() == null || symbolQuote.getRate() == 0.0) {
            if (symbolQuote.getLast() != null && info.getReferencePrice() != null) {
                info.setRate((symbolQuote.getLast() - info.getReferencePrice()) / info.getReferencePrice() * 100);
            } else {
                info.setRate(0.0);
            }
        } else {
            info.setRate(symbolQuote.getRate());
        }
        if (symbolQuote.getTradingVolume() != null && symbolQuote.getTradingVolume() > 0) {
            info.setTradingVolume(symbolQuote.getTradingVolume());
        }
        if (symbolQuote.getTradingValue() != null && symbolQuote.getTradingValue() > 0) {
            info.setTradingValue(symbolQuote.getTradingValue());
        }
        info.setUpdatedAt(new Date());
        info.setSequence(symbolQuote.getSequence());
        info.setTime(symbolQuote.getTime());

        // stock + cw
        if (info.getType().equals(SymbolTypeEnum.STOCK) ||
                info.getType().equals(SymbolTypeEnum.CW)) {
            if (symbolQuote.getTurnoverRate() != null) {
                info.setTurnoverRate(symbolQuote.getTurnoverRate());
            }
            if (symbolQuote.getForeignerMatchBuyValue() != null) {
                info.setForeignerBuyValue(symbolQuote.getForeignerMatchBuyValue());
            }
            if (symbolQuote.getForeignerMatchSellValue() != null) {
                info.setForeignerSellValue(symbolQuote.getForeignerMatchSellValue());
            }
            if (symbolQuote.getForeignerTotalRoom() != null) {
                info.setForeignerTotalRoom(symbolQuote.getForeignerTotalRoom());
            }
            if (symbolQuote.getForeignerCurrentRoom() != null) {
                info.setForeignerCurrentRoom(symbolQuote.getForeignerCurrentRoom());
            }
            if (symbolQuote.getBidVolume() != null) {
                info.setBidVolume(symbolQuote.getBidVolume());
            }
            if (symbolQuote.getOfferVolume() != null) {
                info.setOfferVolume(symbolQuote.getOfferVolume());
            }
            if (symbolQuote.getTotalBidCount() != null) {
                info.setTotalBidCount(symbolQuote.getTotalBidCount());
            }
            if (symbolQuote.getTotalOfferCount() != null) {
                info.setTotalOfferCount(symbolQuote.getTotalOfferCount());
            }
        }
        if (info.getType().equals(SymbolTypeEnum.INDEX)) {
            info.setUpCount(symbolQuote.getUpCount());
            info.setDownCount(symbolQuote.getDownCount());
            info.setFloorCount(symbolQuote.getFloorCount());
            info.setCeilingCount(symbolQuote.getCeilingCount());
            info.setUnchangedCount(symbolQuote.getUnchangedCount());
        }
        if (info.getType().equals(SymbolTypeEnum.FUTURES)) {
            if (symbolQuote.getBasis() != null) {
                info.setBasis(symbolQuote.getBasis());
            }
        }
        if (!info.getType().equals(SymbolTypeEnum.INDEX)) {
            info.setBidPrice(symbolQuote.getBidPrice());
            info.setOfferPrice(symbolQuote.getOfferPrice());
            if (symbolQuote.getAveragePrice() != null && symbolQuote.getAveragePrice() > 0) {
                info.setAveragePrice(symbolQuote.getAveragePrice());
            }
            info.setHighTime(symbolQuote.getHighTime());
            info.setLowTime(symbolQuote.getLowTime());
            if (symbolQuote.getTotalBidVolume() != null && symbolQuote.getTotalBidVolume() > 0) {
                info.setTotalBidVolume(symbolQuote.getTotalBidVolume());
            }
            if (symbolQuote.getTotalOfferVolume() != null && symbolQuote.getTotalOfferVolume() > 0) {
                info.setTotalOfferVolume(symbolQuote.getTotalOfferVolume());
            }
            info.setMatchedBy(symbolQuote.getMatchedBy());
            info.setMatchingVolume(symbolQuote.getMatchingVolume());
            if (symbolQuote.getForeignerBuyVolume() != null && symbolQuote.getForeignerBuyVolume() > 0) {
                info.setForeignerBuyVolume(symbolQuote.getForeignerBuyVolume());
            }
            if (symbolQuote.getForeignerSellVolume() != null && symbolQuote.getForeignerSellVolume() > 0) {
                info.setForeignerSellVolume(symbolQuote.getForeignerSellVolume());
            }
            if (info.getLowPrice52Week() != null && info.getHighPrice52Week() != null) {
                info.setHighPrice52Week(info.getHighPrice52Week() < symbolQuote.getHigh() ? symbolQuote.getHigh()
                        : info.getHighPrice52Week());
                info.setHighPrice52Week(info.getLowPrice52Week() > symbolQuote.getLow() || info.getLowPrice52Week() == 0
                        ? symbolQuote.getLow()
                        : info.getLowPrice52Week());
            }
        }
    }

    public static void updateByExtraQuote(SymbolInfo info, SymbolInfo extraQuote) {
        info.setUpdatedBy(extraQuote.getClass().getSimpleName());
        // extra 1: HOSE_LE
        if (extraQuote.getTradingVolume() != null && extraQuote.getTradingVolume() > 0) {
            if (extraQuote.getTradingVolume() >= info.getTradingVolume()) {
                info.setTradingVolume(extraQuote.getTradingVolume());
                if (extraQuote.getTradingValue() != null) {
                    info.setTradingValue(extraQuote.getTradingValue());
                }
                if (extraQuote.getHigh() != null) {
                    info.setHigh(extraQuote.getHigh());
                }
                if (extraQuote.getLow() != null) {
                    info.setLow(extraQuote.getLow());
                }
                if (extraQuote.getAveragePrice() != null) {
                    info.setAveragePrice(extraQuote.getAveragePrice());
                }
            } else {
                log.warn("ignore extra quote because of old tradingVolume");
            }
        }
        // extra 2: HOSE_TR + extra 3: HOSE_PO
        if (extraQuote.getForeignerBuyVolume() != null && extraQuote.getForeignerBuyVolume() > 0) {
            info.setForeignerBuyVolume(extraQuote.getForeignerBuyVolume());
        }
        if (extraQuote.getForeignerSellVolume() != null && extraQuote.getForeignerSellVolume() > 0) {
            info.setForeignerSellVolume(extraQuote.getForeignerSellVolume());
        }
        if (extraQuote.getForeignerTotalRoom() != null && extraQuote.getForeignerTotalRoom() > 0) {
            info.setForeignerTotalRoom(extraQuote.getForeignerTotalRoom());
        }
        if (extraQuote.getForeignerCurrentRoom() != null && extraQuote.getForeignerCurrentRoom() > 0) {
            info.setForeignerCurrentRoom(extraQuote.getForeignerCurrentRoom());
        }
        if (extraQuote.getExpectedPrice() != null && extraQuote.getExpectedPrice() > 0) {
            info.setExpectedPrice(extraQuote.getExpectedPrice());
        }

        // basis by VN30 quote
        if (extraQuote.getBasis() != null && extraQuote.getBasis() != 0) {
            info.setBasis(extraQuote.getBasis());
        }

        // si_message (HNXStockInfo)
        if (extraQuote.getTotalBidVolume() != null && extraQuote.getTotalBidVolume() > 0) {
            info.setTotalBidVolume(extraQuote.getTotalBidVolume());
        }
        if (extraQuote.getTotalOfferVolume() != null && extraQuote.getTotalOfferVolume() > 0) {
            info.setTotalOfferVolume(extraQuote.getTotalOfferVolume());
        }

        // ep_message
        if (extraQuote.getExpectedPrice() != null) {
            info.setExpectedPrice(extraQuote.getExpectedPrice());
        }
        if (extraQuote.getExpectedChange() != null) {
            info.setExpectedChange(extraQuote.getExpectedChange());
        }
        if (extraQuote.getExpectedRate() != null) {
            info.setExpectedRate(extraQuote.getExpectedRate());
        }
        if (extraQuote.getExpectedVolume() != null) {
            info.setExpectedVolume(extraQuote.getExpectedVolume());
        }

        // bi_message (HnxIndexExtraInfo)
        if (extraQuote.getUpCount() != null) {
            info.setUpCount(extraQuote.getUpCount());
        }
        if (extraQuote.getDownCount() != null) {
            info.setDownCount(extraQuote.getDownCount());
        }
        if (extraQuote.getUnchangedCount() != null) {
            info.setUnchangedCount(extraQuote.getUnchangedCount());
        }
        if (extraQuote.getCeilingCount() != null) {
            info.setCeilingCount(extraQuote.getCeilingCount());
        }
        if (extraQuote.getFloorCount() != null) {
            info.setFloorCount(extraQuote.getFloorCount());
        }

        // RtsAMatching message
        if (extraQuote.getCwPremium() != null) {
            info.setCwPremium(extraQuote.getCwPremium());
        }
        if (extraQuote.getBreakEven() != null) {
            info.setBreakEven(extraQuote.getBreakEven());
        }

        // iNAV
        if (extraQuote.getINAV() != null) {
            info.setINAV(extraQuote.getINAV());
        }
        if (extraQuote.getIIndexValue() != null) {
            info.setIIndexValue(extraQuote.getIIndexValue());
        }
    }

    public static void updateByDealNotice(SymbolInfo info, DealNotice dealNotice) {
        info.setUpdatedBy(dealNotice.getClass().getSimpleName());
        info.setUpdatedAt(new Date());
        info.setPtTradingVolume(
                (info.getPtTradingVolume() == null ? 0L : info.getPtTradingVolume()) + dealNotice.getMatchVolume());
        info.setPtTradingValue(
                (info.getPtTradingValue() == null ? 0L : info.getPtTradingValue()) + dealNotice.getMatchValue());
    }

    public static void updateBySymbolInfoUpdate(SymbolInfo info, SymbolInfoUpdate symbolInfoUpdate) {
        info.setUpdatedBy(symbolInfoUpdate.getClass().getSimpleName());

        if (StringUtils.isNotBlank(symbolInfoUpdate.getName())) {
            info.setName(symbolInfoUpdate.getName());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getNameEn())) {
            info.setNameEn(symbolInfoUpdate.getNameEn());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getMarketType())) {
            info.setMarketType(symbolInfoUpdate.getMarketType());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getSecuritiesType())) {
            info.setSecuritiesType(symbolInfoUpdate.getSecuritiesType());
        }
        if (symbolInfoUpdate.getOpen() != null) {
            info.setOpen(symbolInfoUpdate.getOpen());
        }
        if (symbolInfoUpdate.getHigh() != null) {
            info.setHigh(symbolInfoUpdate.getHigh());
        }
        if (symbolInfoUpdate.getLow() != null) {
            info.setLow(symbolInfoUpdate.getLow());
        }
        if (symbolInfoUpdate.getLast() != null) {
            info.setLast(symbolInfoUpdate.getLast());
        }
        if (symbolInfoUpdate.getChange() != null) {
            info.setChange(symbolInfoUpdate.getChange());
        }
        if (symbolInfoUpdate.getRate() != null) {
            info.setRate(symbolInfoUpdate.getRate());
        }
        if (symbolInfoUpdate.getTradingVolume() != null && symbolInfoUpdate.getTradingVolume() > 0) {
            info.setTradingVolume(symbolInfoUpdate.getTradingVolume());
        }
        if (symbolInfoUpdate.getTradingValue() != null && symbolInfoUpdate.getTradingValue() > 0) {
            info.setTradingValue(symbolInfoUpdate.getTradingValue());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getRefCode())) {
            info.setRefCode(symbolInfoUpdate.getRefCode());
        }
        if (symbolInfoUpdate.getCwPremium() != null) {
            info.setCwPremium(symbolInfoUpdate.getCwPremium());
        }

        // FUTURES/STOCK/CW
        if (SymbolTypeEnum.STOCK.equals(symbolInfoUpdate.getType())
                || SymbolTypeEnum.FUTURES.equals(symbolInfoUpdate.getType())
                || SymbolTypeEnum.CW.equals(symbolInfoUpdate.getType())) {
            if (symbolInfoUpdate.getExpectedPrice() != null) {
                info.setExpectedPrice(symbolInfoUpdate.getExpectedPrice());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getCeilingFloorEqual())) {
                info.setCeilingFloorEqual(symbolInfoUpdate.getCeilingFloorEqual());
            }
            if (symbolInfoUpdate.getCeilingPrice() != null) {
                info.setCeilingPrice(symbolInfoUpdate.getCeilingPrice());
            }
            if (symbolInfoUpdate.getFloorPrice() != null) {
                info.setFloorPrice(symbolInfoUpdate.getFloorPrice());
            }
            if (symbolInfoUpdate.getReferencePrice() != null) {
                info.setReferencePrice(symbolInfoUpdate.getReferencePrice());
            }
            if (symbolInfoUpdate.getAveragePrice() != null) {
                info.setAveragePrice(symbolInfoUpdate.getAveragePrice());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getHighTime())) {
                info.setHighTime(symbolInfoUpdate.getHighTime());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getLowTime())) {
                info.setLowTime(symbolInfoUpdate.getLowTime());
            }
            if (symbolInfoUpdate.getPtTradingVolume() != null) {
                info.setPtTradingVolume(symbolInfoUpdate.getPtTradingVolume());
            }
            if (symbolInfoUpdate.getPtTradingValue() != null) {
                info.setPtTradingValue(symbolInfoUpdate.getPtTradingValue());
            }
            if (symbolInfoUpdate.getTurnoverRate() != null) {
                info.setTurnoverRate(symbolInfoUpdate.getTurnoverRate());
            }
            if (symbolInfoUpdate.getListedQuantity() != null) {
                info.setListedQuantity(symbolInfoUpdate.getListedQuantity());
            }
            if (symbolInfoUpdate.getHighPrice52Week() != null) {
                info.setHighPrice52Week(symbolInfoUpdate.getHighPrice52Week());
            }
            if (symbolInfoUpdate.getLowPrice52Week() != null) {
                info.setLowPrice52Week(symbolInfoUpdate.getLowPrice52Week());
            }
            if (symbolInfoUpdate.getBidPrice() != null) {
                info.setBidPrice(symbolInfoUpdate.getBidPrice());
            }
            if (symbolInfoUpdate.getOfferPrice() != null) {
                info.setOfferPrice(symbolInfoUpdate.getOfferPrice());
            }
            if (symbolInfoUpdate.getTotalBidVolume() != null) {
                info.setTotalBidVolume(symbolInfoUpdate.getTotalBidVolume());
            }
            if (symbolInfoUpdate.getTotalOfferVolume() != null) {
                info.setTotalOfferVolume(symbolInfoUpdate.getTotalOfferVolume());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getMatchedBy())) {
                info.setMatchedBy(symbolInfoUpdate.getMatchedBy());
            }
            if (symbolInfoUpdate.getMatchingVolume() != null) {
                info.setMatchingVolume(symbolInfoUpdate.getMatchingVolume());
            }
            if (symbolInfoUpdate.getBidOfferList() != null) {
                info.setBidOfferList(symbolInfoUpdate.getBidOfferList());
            }
        }

        // STOCK + CW + INDEX
        if (SymbolTypeEnum.STOCK.equals(symbolInfoUpdate.getType())
                || SymbolTypeEnum.INDEX.equals(symbolInfoUpdate.getType())
                || SymbolTypeEnum.CW.equals(symbolInfoUpdate.getType())) {
            if (symbolInfoUpdate.getPriorTradingVolume() != null) {
                info.setPriorTradingVolume(symbolInfoUpdate.getPriorTradingVolume());
            }
        }

        // STOCK + FUTURES
        if (SymbolTypeEnum.STOCK.equals(symbolInfoUpdate.getType())
                || SymbolTypeEnum.FUTURES.equals(symbolInfoUpdate.getType())) {

            if (StringUtils.isNotBlank(symbolInfoUpdate.getRights())) {
                info.setRights(symbolInfoUpdate.getRights());
            }
            if (symbolInfoUpdate.getParValue() != null) {
                info.setParValue(symbolInfoUpdate.getParValue());
            }
            if (symbolInfoUpdate.getForeignerBuyVolume() != null && symbolInfoUpdate.getForeignerBuyVolume() > 0) {
                info.setForeignerBuyVolume(symbolInfoUpdate.getForeignerBuyVolume());
            }
            if (symbolInfoUpdate.getForeignerSellVolume() != null && symbolInfoUpdate.getForeignerSellVolume() > 0) {
                info.setForeignerSellVolume(symbolInfoUpdate.getForeignerSellVolume());
            }
            if (symbolInfoUpdate.getForeignerBuyValue() != null) {
                info.setForeignerBuyValue(symbolInfoUpdate.getForeignerBuyValue());
            }
            if (symbolInfoUpdate.getForeignerSellValue() != null) {
                info.setForeignerSellValue(symbolInfoUpdate.getForeignerSellValue());
            }
            if (symbolInfoUpdate.getForeignerTotalRoom() != null) {
                info.setForeignerTotalRoom(symbolInfoUpdate.getForeignerTotalRoom());
            }
            if (symbolInfoUpdate.getForeignerCurrentRoom() != null) {
                info.setForeignerCurrentRoom(symbolInfoUpdate.getForeignerCurrentRoom());
            }
        }

        // STOCK
        if (SymbolTypeEnum.STOCK.equals(symbolInfoUpdate.getType())) {
            if (symbolInfoUpdate.getBidVolume() != null) {
                info.setBidVolume(symbolInfoUpdate.getBidVolume());
            }
            if (symbolInfoUpdate.getOfferVolume() != null) {
                info.setOfferVolume(symbolInfoUpdate.getOfferVolume());
            }
            if (symbolInfoUpdate.getTotalBidCount() != null) {
                info.setTotalBidCount(symbolInfoUpdate.getTotalBidCount());
            }
            if (symbolInfoUpdate.getTotalOfferCount() != null) {
                info.setTotalOfferCount(symbolInfoUpdate.getTotalOfferCount());
            }
        }

        // CW
        if (SymbolTypeEnum.CW.equals(symbolInfoUpdate.getType())) {
            if (StringUtils.isNotBlank(symbolInfoUpdate.getIssuerName())) {
                info.setIssuerName(symbolInfoUpdate.getIssuerName());
            }
            if (symbolInfoUpdate.getExercisePrice() != null) {
                info.setExercisePrice(symbolInfoUpdate.getExercisePrice());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getExerciseRatio())) {
                info.setExerciseRatio(symbolInfoUpdate.getExerciseRatio());
            }
            if (symbolInfoUpdate.getBreakEven() != null) {
                info.setBreakEven(symbolInfoUpdate.getBreakEven());
            }
            if (symbolInfoUpdate.getImpliedVolatility() != null) {
                info.setImpliedVolatility(symbolInfoUpdate.getImpliedVolatility());
            }
            if (symbolInfoUpdate.getParity() != null) {
                info.setParity(symbolInfoUpdate.getParity());
            }
            if (symbolInfoUpdate.getDelta() != null) {
                info.setDelta(symbolInfoUpdate.getDelta());
            }
            if (symbolInfoUpdate.getGearingRt() != null) {
                info.setGearingRt(symbolInfoUpdate.getGearingRt());
            }
            if (symbolInfoUpdate.getCapitalFulcrumPoint() != null) {
                info.setCapitalFulcrumPoint(symbolInfoUpdate.getCapitalFulcrumPoint());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getUnderlyingSymbol())) {
                info.setUnderlyingSymbol(symbolInfoUpdate.getUnderlyingSymbol());
            }
            if (symbolInfoUpdate.getUnderlyingPrice() != null) {
                info.setUnderlyingPrice(symbolInfoUpdate.getUnderlyingPrice());
            }
            if (symbolInfoUpdate.getUnderlyingChange() != null) {
                info.setUnderlyingChange(symbolInfoUpdate.getUnderlyingChange());
            }
            if (symbolInfoUpdate.getUnderlyingRate() != null) {
                info.setUnderlyingRate(symbolInfoUpdate.getUnderlyingRate());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getLastTradingDate())) {
                try {
                    info.setLastTradingDate(DefaultUtils.DATE_FORMAT().parse(symbolInfoUpdate.getLastTradingDate()));
                } catch (ParseException e) {
                    log.error("lastTradingDate invalid: {}", symbolInfoUpdate.getLastTradingDate());
                }
            }
        }

        // FUTURES/CW
        if (SymbolTypeEnum.FUTURES.equals(symbolInfoUpdate.getType())
                || SymbolTypeEnum.CW.equals(symbolInfoUpdate.getType())) {
            if (StringUtils.isNotBlank(symbolInfoUpdate.getMaturityDate())) {
                try {
                    info.setMaturityDate(DefaultUtils.DATE_FORMAT().parse(symbolInfoUpdate.getMaturityDate()));
                } catch (ParseException e) {
                    log.error("maturityDate invalid: {}", symbolInfoUpdate.getMaturityDate());
                }
            }
            if (symbolInfoUpdate.getUnderlyingRate() != null) {
                info.setUnderlyingRate(symbolInfoUpdate.getUnderlyingRate());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getControlCode())) {
                info.setControlCode(symbolInfoUpdate.getControlCode());
            }
            if (symbolInfoUpdate.getChangeOfTotalBidVolume() != null) {
                info.setChangeOfTotalBidVolume(symbolInfoUpdate.getChangeOfTotalBidVolume());
            }
            if (symbolInfoUpdate.getChangeOfTotalOfferVolume() != null) {
                info.setChangeOfTotalOfferVolume(symbolInfoUpdate.getChangeOfTotalOfferVolume());
            }
            if (symbolInfoUpdate.getDiffBidOffer() != null) {
                info.setDiffBidOffer(symbolInfoUpdate.getDiffBidOffer());
            }
        }

        // FUTURES
        if (SymbolTypeEnum.FUTURES.equals(symbolInfoUpdate.getType())) {
            if (symbolInfoUpdate.getPriorVolume() != null) {
                info.setPriorVolume(symbolInfoUpdate.getPriorVolume());
            }
            if (symbolInfoUpdate.getHighLowYearData() != null) {
                info.setHighLowYearData(symbolInfoUpdate.getHighLowYearData());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getBaseCode())) {
                info.setBaseCode(symbolInfoUpdate.getBaseCode());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getBaseCodeSecuritiesType())) {
                info.setBaseCodeSecuritiesType(symbolInfoUpdate.getBaseCodeSecuritiesType());
            }
            if (symbolInfoUpdate.getOpenInterest() != null) {
                info.setOpenInterest(symbolInfoUpdate.getOpenInterest());
            }
            if (symbolInfoUpdate.getOpenInterestChange() != null) {
                info.setOpenInterestChange(symbolInfoUpdate.getOpenInterestChange());
            }
            if (symbolInfoUpdate.getNormalForeignerBuyVolume() != null) {
                info.setNormalForeignerBuyVolume(symbolInfoUpdate.getNormalForeignerBuyVolume());
            }
            if (symbolInfoUpdate.getNormalForeignerBuyValue() != null) {
                info.setNormalForeignerBuyValue(symbolInfoUpdate.getNormalForeignerBuyValue());
            }
            if (symbolInfoUpdate.getNormalForeignerSellVolume() != null) {
                info.setNormalForeignerSellVolume(symbolInfoUpdate.getNormalForeignerSellVolume());
            }
            if (symbolInfoUpdate.getNormalForeignerSellValue() != null) {
                info.setNormalForeignerSellValue(symbolInfoUpdate.getNormalForeignerSellValue());
            }
            if (symbolInfoUpdate.getPtForeignerTotalBuyVolume() != null) {
                info.setPtForeignerTotalBuyVolume(symbolInfoUpdate.getPtForeignerTotalBuyVolume());
            }
            if (symbolInfoUpdate.getPtForeignerTotalBuyValue() != null) {
                info.setPtForeignerTotalBuyValue(symbolInfoUpdate.getPtForeignerTotalBuyValue());
            }
            if (symbolInfoUpdate.getPtForeignerTotalSellVolume() != null) {
                info.setPtForeignerTotalSellVolume(symbolInfoUpdate.getPtForeignerTotalSellVolume());
            }
            if (symbolInfoUpdate.getPtForeignerTotalSellValue() != null) {
                info.setPtForeignerTotalSellValue(symbolInfoUpdate.getPtForeignerTotalSellValue());
            }
            if (StringUtils.isNotBlank(symbolInfoUpdate.getFirstTradingDate())) {
                try {
                    info.setFirstTradingDate(DefaultUtils.DATE_FORMAT().parse(symbolInfoUpdate.getFirstTradingDate()));
                } catch (ParseException e) {
                    log.error("firstTradingDate invalid: {}", symbolInfoUpdate.getFirstTradingDate());
                }
            }
            if (symbolInfoUpdate.getRemainDate() != null) {
                info.setRemainDate(symbolInfoUpdate.getRemainDate());
            }
            if (symbolInfoUpdate.getTheoryPrice() != null) {
                info.setTheoryPrice(symbolInfoUpdate.getTheoryPrice());
            }
            if (symbolInfoUpdate.getBasis() != null) {
                info.setBasis(symbolInfoUpdate.getBasis());
            }
            if (symbolInfoUpdate.getTheoryBasis() != null) {
                info.setTheoryBasis(symbolInfoUpdate.getTheoryBasis());
            }
            if (symbolInfoUpdate.getMarketBasis() != null) {
                info.setMarketBasis(symbolInfoUpdate.getMarketBasis());
            }
            if (symbolInfoUpdate.getDisparateRate() != null) {
                info.setDisparate(symbolInfoUpdate.getDisparate());
            }
            if (symbolInfoUpdate.getDisparateRate() != null) {
                info.setDisparateRate(symbolInfoUpdate.getDisparateRate());
            }
        }

        // INDEX
        if (SymbolTypeEnum.INDEX.equals(symbolInfoUpdate.getType())) {
            if (symbolInfoUpdate.getUpCount() != null) {
                info.setUpCount(symbolInfoUpdate.getUpCount());
            }
            if (symbolInfoUpdate.getCeilingCount() != null) {
                info.setCeilingCount(symbolInfoUpdate.getCeilingCount());
            }
            if (symbolInfoUpdate.getDownCount() != null) {
                info.setDownCount(symbolInfoUpdate.getDownCount());
            }
            if (symbolInfoUpdate.getFloorCount() != null) {
                info.setFloorCount(symbolInfoUpdate.getFloorCount());
            }
            if (symbolInfoUpdate.getUnchangedCount() != null) {
                info.setUnchangedCount(symbolInfoUpdate.getUnchangedCount());
            }
            if (symbolInfoUpdate.getIsHighlight() != null) {
                info.setIsHighlight(symbolInfoUpdate.getIsHighlight());
            }
            if (symbolInfoUpdate.getTradeCount() != null) {
                info.setTradeCount(symbolInfoUpdate.getTradeCount());
            }
            if (symbolInfoUpdate.getUnTradeCount() != null) {
                info.setUnTradeCount(symbolInfoUpdate.getUnTradeCount());
            }
        }

        // FIX data:
        if (StringUtils.isNotBlank(symbolInfoUpdate.getFixSecurityType())) {
            info.setFixSecurityType(symbolInfoUpdate.getFixSecurityType());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getCfiCode())) {
            info.setCfiCode(symbolInfoUpdate.getCfiCode());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getCurrency())) {
            info.setCurrency(symbolInfoUpdate.getCurrency());
        }
        if (StringUtils.isNotBlank(symbolInfoUpdate.getSecurityExchange())) {
            info.setSecurityExchange(symbolInfoUpdate.getSecurityExchange());
        }
        if (symbolInfoUpdate.getRoundLot() != null) {
            info.setRoundLot(symbolInfoUpdate.getRoundLot());
        }
        if (symbolInfoUpdate.getMinTradeVolume() != null) {
            info.setMinTradeVolume(symbolInfoUpdate.getMinTradeVolume());
        }
        if (symbolInfoUpdate.getContractMultiplier() != null) {
            info.setContractMultiplier(symbolInfoUpdate.getContractMultiplier());
        }
    }

    public static void fromSymbolQuote(SymbolQuoteMinute symbolQuoteMinute, SymbolQuote symbolQuote) {
        symbolQuoteMinute.setCode(symbolQuote.getCode());
        symbolQuoteMinute.setRefCode(symbolQuote.getRefCode());
        String hourMinute = symbolQuote.getTime().substring(0, 4);
        symbolQuoteMinute.setTime(symbolQuote.getTime());
        symbolQuoteMinute.setOpen(symbolQuote.getLast());
        symbolQuoteMinute.setHigh(symbolQuote.getLast());
        symbolQuoteMinute.setLow(symbolQuote.getLast());
        symbolQuoteMinute.setLast(symbolQuote.getLast());
        symbolQuoteMinute.setTradingVolume(symbolQuote.getTradingVolume());
        symbolQuoteMinute.setTradingValue(symbolQuote.getTradingValue());
        symbolQuoteMinute.setPeriodTradingVolume(symbolQuote.getMatchingVolume());
        symbolQuoteMinute.setDate(symbolQuote.getDate());
        symbolQuoteMinute.setMilliseconds(symbolQuote.getMilliseconds());
        symbolQuoteMinute.setId(symbolQuote.getCode() + "_"
                + DefaultUtils.DATE_FORMAT().format(symbolQuoteMinute.getDate()) + hourMinute);
    }

    public static void updateByQuote(SymbolQuoteMinute minute, SymbolQuote symbolQuote) {
        minute.setHigh(Math.max(minute.getHigh(), symbolQuote.getLast()));
        minute.setLow(Math.min(minute.getLow(), symbolQuote.getLast()));
        minute.setLast(symbolQuote.getLast());
        minute.setTime(symbolQuote.getTime());
        minute.setTradingVolume(symbolQuote.getTradingVolume());
        minute.setTradingValue(symbolQuote.getTradingValue());
        minute.setPeriodTradingVolume(minute.getPeriodTradingVolume() + symbolQuote.getMatchingVolume());
        minute.setDate(symbolQuote.getDate());
        minute.setMilliseconds(symbolQuote.getMilliseconds());
    }

    public static void updateDailyByQuote(SymbolDaily daily, SymbolQuote symbolQuote) {
        double high = Math.max(daily.getHigh() == null ? 0 : daily.getHigh(), symbolQuote.getHigh());
        double low = (daily.getLow() != null && daily.getLow() > 0)
                ? Math.min(daily.getLow(), symbolQuote.getLow())
                : symbolQuote.getLow();
        daily.setOpen(symbolQuote.getOpen());
        daily.setLow(low);
        daily.setHigh(high);
        daily.setLast(symbolQuote.getLast());
        daily.setChange(symbolQuote.getChange());
        daily.setRate(symbolQuote.getRate());
        daily.setTradingVolume(symbolQuote.getTradingVolume());
        daily.setTradingValue(symbolQuote.getTradingValue());
        daily.setUpdatedAt(new Date());
    }

    public static void updateByExtraQuote(SymbolDaily daily, SymbolInfo extraQuote) {
        // extra 1: HOSE_LE
        if (extraQuote.getTradingVolume() != null && extraQuote.getTradingVolume() > 0
                && extraQuote.getTradingVolume() >= daily.getTradingVolume()) {
            daily.setTradingVolume(extraQuote.getTradingVolume());
            if (extraQuote.getTradingValue() != null) {
                daily.setTradingVolume(extraQuote.getTradingValue().longValue());
            }
            if (extraQuote.getHigh() != null) {
                daily.setHigh(extraQuote.getHigh());
            }
            if (extraQuote.getLow() != null) {
                daily.setLow(extraQuote.getLow());
            }
        }
        if (extraQuote.getINAV() != null) {
            daily.setINAV(extraQuote.getINAV());
        }
        if (extraQuote.getIIndexValue() != null) {
            daily.setIIndexValue(extraQuote.getIIndexValue());
        }
    }

    public static void fromSymbolInfo(SymbolDaily daily, SymbolInfo symbolInfo) {
        String DEFAULT_TIME = "120000";
        daily.setId(symbolInfo.getCode() + "_" + DefaultUtils.DATE_FORMAT().format(new Date()));
        daily.setCode(symbolInfo.getCode());
        daily.setChange(symbolInfo.getChange());
        daily.setHigh(symbolInfo.getHigh());
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
        Date date = new Date();
        try {
            daily.setDate(DefaultUtils.DATETIME_FORMAT().parse(simpleDateFormat.format(date) + DEFAULT_TIME));
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        daily.setLast(symbolInfo.getLast());
        daily.setLow(symbolInfo.getLow());
        daily.setOpen(symbolInfo.getOpen());
        daily.setReferencePrice(symbolInfo.getReferencePrice());
        if (daily.getLast() == null || daily.getLast() <= 0) {
            daily.setLast(daily.getReferencePrice());
        }
        daily.setRate(symbolInfo.getRate());
        daily.setRefCode(symbolInfo.getRefCode());
        daily.setTradingValue(symbolInfo.getTradingValue());
        daily.setTradingVolume(symbolInfo.getTradingVolume());
        daily.setCreatedAt(date);
        daily.setUpdatedAt(date);
        daily.setINAV(symbolInfo.getINAV());
        daily.setIIndexValue(symbolInfo.getIIndexValue());
    }

    private static <T> T nonNull(T v1, T v2, BiFunction<T, T, T> selector) {
        return v1 != null ? (v2 != null ? selector.apply(v1, v2) : v1) : v2;
    }
}
