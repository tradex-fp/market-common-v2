package com.difisoft.market.common;

import com.difisoft.file.FileService;
import com.difisoft.file.FileUtils;
import com.difisoft.market.common.constants.RedisConstant;
import com.difisoft.market.common.repository.IndexStockListRepository;
import com.difisoft.market.common.repository.SymbolDailyRepository;
import com.difisoft.market.common.repository.SymbolInfoRepository;
import com.difisoft.market.common.repository.SymbolInfoRollerRepository;
import com.difisoft.market.model.common.RefreshNotify;
import com.difisoft.market.model.constant.Constants;
import com.difisoft.market.model.constant.IndexTypeEnum;
import com.difisoft.market.model.constant.MarketTypeEnum;
import com.difisoft.market.model.constant.SymbolTypeEnum;
import com.difisoft.market.model.v2.MarketDataResponse;
import com.difisoft.market.model.v2.db.IndexStockList;
import com.difisoft.market.model.v2.db.SymbolDaily;
import com.difisoft.market.model.v2.db.SymbolInfo;
import com.difisoft.market.model.v2.db.SymbolInfoRoller;
import com.difisoft.market.model.v2.realtime.SymbolInfoUpdate;
import com.difisoft.redis.RedisDao;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MarketInit {
    private final static Logger log = LoggerFactory.getLogger(MarketInit.class);

    private final RedisDao redisDao;
    private final SymbolInfoRepository symbolInfoRepository;
    private final IndexStockListRepository indexStockListRepository;
    private final KafkaSender kafkaSender;
    private final Conf conf;
    private final ObjectMapper objectMapper;
    private final FileService fileService;
    private final SymbolDailyRepository symbolDailyRepository;

    private final SymbolInfoRollerRepository symbolInfoRollerRepository;

    public MarketInit(RedisDao redisDao,
                      SymbolInfoRepository symbolInfoRepository,
                      IndexStockListRepository indexStockListRepository,
                      KafkaSender kafkaSender,
                      Conf conf,
                      ObjectMapper objectMapper,
                      FileService fileService,
                      SymbolInfoRollerRepository symbolInfoRollerRepository,
                      SymbolDailyRepository symbolDailyRepository) {
        this.redisDao = redisDao;
        this.symbolInfoRepository = symbolInfoRepository;
        this.indexStockListRepository = indexStockListRepository;
        this.kafkaSender = kafkaSender;
        this.conf = conf;
        this.objectMapper = objectMapper;
        this.fileService = fileService;
        this.symbolDailyRepository = symbolDailyRepository;
        this.symbolInfoRollerRepository = symbolInfoRollerRepository;
    }

    public void sendSymbolInfoUpdate(String groupId, String topic, Collection<SymbolInfo> symbolInfoList, Consumer<SymbolInfoUpdate.CommandGroup> settingClean) {
        int groupIndex = 0;
        for (SymbolInfo symbol : symbolInfoList) {
            SymbolInfoUpdate symbolInfoUpdate = new SymbolInfoUpdate(symbol);
            SymbolInfoUpdate.CommandGroup command = new SymbolInfoUpdate.CommandGroup();
            command.setGroupId(groupId);
            command.setIndexInGroup(groupIndex);
            if (groupIndex == 0) {
                command.setTotalSymbols(symbolInfoList.size());
                settingClean.accept(command);
            }
            symbolInfoUpdate.setCommand(command);
            kafkaSender.send(topic, "Update", symbolInfoUpdate);
            groupIndex++;
        }
    }

    public void init(Collection<SymbolInfo> symbolInfoList) {
        kafkaSender.send("marketInit", "/startInit", "");

        try {
            log.warn("check roller data...");
            Map<String, SymbolInfoRoller> symbolInfoRollerMap = this.symbolInfoRollerRepository.findAll().stream().
                    collect(Collectors.toMap(SymbolInfoRoller::getId, Function.identity()));
            log.warn("total roller: {}", symbolInfoRollerMap.size());
            symbolInfoList.forEach(it -> {
                log.warn("SymbolInfo Item {}", it);
                if (it != null && it.getId() != null) {
                    SymbolInfoRoller roller = symbolInfoRollerMap.get(it.getId());
                    if (roller != null) {
                        it.update(roller);
                    }
                }
            });
        } catch (Exception e) {
            log.error("fail to get roller data", e);
        }

        Map<String, SymbolInfo> oldSymbolInfoMap = this.symbolInfoRepository.findAll().stream().
                collect(Collectors.toMap(SymbolInfo::getId, Function.identity()));
        List<String> addedSymbols = new ArrayList<>();
        symbolInfoList.forEach(it -> {
            log.warn("SymbolInfo Item {}", it);
            if (it != null && it.getId() != null) {
                if (oldSymbolInfoMap.containsKey(it.getId())) {
                    oldSymbolInfoMap.remove(it.getId());
                } else {
                    addedSymbols.add(it.getId());
                }
            }
        });
        log.warn("added {} new symbols: {}", addedSymbols.size(), addedSymbols);
        log.warn("removed {} old symbols: {}", oldSymbolInfoMap.size(), oldSymbolInfoMap.keySet());
        this.symbolInfoRepository.deleteAll();
        log.info("deleteAll Symbols");
        this.symbolInfoRepository.saveAll(symbolInfoList);
        log.info("saveAll new Symbols");
        this.updateIndexStockList(symbolInfoList);
        log.info("update index stock list");
        this.updateRedisData(symbolInfoList);
        log.info("update redis data");
        uploadMarketDataFile(symbolInfoList);
        log.info("upload market data file");
        saveSymbolDaily(symbolInfoList);
        log.info("save symbol daily");
        kafkaSender.send("marketInit", "/endInit", new HashMap<String, String>());
        kafkaSender.send("refreshData", "/refreshData", RefreshNotify.getNotifyMarketData());
        log.info("========================= FINISH DOWNLOAD SYMBOL INFO ============================");
    }

    private void updateRedisData(Collection<SymbolInfo> symbolInfoList) {
        redisDao.deleteAKey(RedisConstant.REDIS_KEY_SYMBOL_INFO);
        redisDao.saveToMap(RedisConstant.REDIS_KEY_SYMBOL_INFO, symbolInfoList, SymbolInfo::getId);
    }

    public void updateIndexStockList(Collection<SymbolInfo> symbolInfoList) {
        updateIndexStockList(symbolInfoList, indexStockListRepository, conf);
    }

    public static void updateIndexStockList(Collection<SymbolInfo> symbolInfoList, IndexStockListRepository indexStockListRepository, Conf conf) {
        List<String> hnxStockList = new ArrayList<>();
        List<String> hoseStockList = new ArrayList<>();
        List<String> upcomStockList = new ArrayList<>();
        IndexStockList hnxIndexStockList = new IndexStockList(conf.getIndexName().getHnx(), hnxStockList, new Date());
        IndexStockList vnIndexStockList = new IndexStockList(conf.getIndexName().getVn(), hoseStockList, new Date());
        IndexStockList upcomIndexStockList = new IndexStockList(conf.getIndexName().getUpcom(), upcomStockList, new Date());
        symbolInfoList.forEach(symbol -> {
            if (SymbolTypeEnum.STOCK == symbol.getType()) {
                if (MarketTypeEnum.HNX.name().equals(symbol.getMarketType())) {
                    hnxStockList.add(symbol.getCode());
                } else if (MarketTypeEnum.HOSE.name().equals(symbol.getMarketType())) {
                    hoseStockList.add(symbol.getCode());
                } else if (MarketTypeEnum.UPCOM.name().equals(symbol.getMarketType())) {
                    upcomStockList.add(symbol.getCode());
                } else {
                    log.error("symbol {} does not have market type {}", symbol.getCode(), symbol.getMarketType());
                }
            }
        });
        indexStockListRepository.deleteById(conf.getIndexName().getHnx());
        indexStockListRepository.insert(hnxIndexStockList);
        indexStockListRepository.deleteById(conf.getIndexName().getVn());
        indexStockListRepository.insert(vnIndexStockList);
        indexStockListRepository.deleteById(conf.getIndexName().getUpcom());
        indexStockListRepository.insert(upcomIndexStockList);
    }

    public void uploadMarketDataFile(Collection<SymbolInfo> symbolInfos) {
        MarketInit.uploadMarketDataFile(symbolInfos, objectMapper, fileService, conf);
    }

    public String uploadFile(String fileName) {
        File file = new File(fileName);
        return fileService.uploadFile(file, conf.getSymbolStaticBucket(), "market_data/" + fileName, false);
    }

    public static void uploadMarketDataFile(Collection<SymbolInfo> symbolInfos, ObjectMapper objectMapper, FileService fileService, Conf conf) {
        List<MarketDataResponse> list = symbolInfos.stream().sorted((v1, v2) -> {
                    if (v1.getType() == v2.getType()) {
                        if (v1.getType() == SymbolTypeEnum.INDEX) {
                            return v1.getIsHighlight().compareTo(v2.getIsHighlight());
                        } else {
                            return v1.getCode().compareTo(v2.getCode());
                        }
                    } else {
                        return v1.getType().compareTo(v2.getType());
                    }
                })
                .map(symbolInfo -> {
                    MarketDataResponse res = new MarketDataResponse();
                    res.setS(symbolInfo.getCode());
                    res.setM(symbolInfo.getMarketType());
                    res.setN1(symbolInfo.getName());
                    res.setN2(symbolInfo.getNameEn());
                    res.setT(symbolInfo.getType().name());
                    res.setLq(symbolInfo.getListedQuantity());
                    res.setRe(symbolInfo.getReferencePrice());
                    res.setLs(symbolInfo.getRoundLot());
                    res.setPc(symbolInfo.getPrevClosePrice());

                    if (symbolInfo.getType() == SymbolTypeEnum.INDEX) {
                        res.setI(symbolInfo.getIsHighlight() != 0 && symbolInfo.getIsHighlight() != Constants.DEFAULT_HIGHLIGHT_NUMBER.intValue());
                        res.setIt(symbolInfo.getIndexType() == IndexTypeEnum.DOMESTIC ? "D" : "F");
                    } else {
                        res.setCe(symbolInfo.getCeilingPrice());
                        res.setFl(symbolInfo.getFloorPrice());
                        if (symbolInfo.getType() == SymbolTypeEnum.STOCK) {
                            if (!StringUtils.hasLength(symbolInfo.getSecuritiesType())) {
                                res.setT(symbolInfo.getSecuritiesType());
                            }
                        }
                        if (symbolInfo.getType() == SymbolTypeEnum.CW) {
                            try {
                                res.setLtd(getDateFormat().format(symbolInfo.getLastTradingDate()));
                            } catch (Exception ex) {
                                log.error("error while convert lastTradingDate to marketDataResponse: {}", symbolInfo.getCode());
                            }
                            try {
                                res.setMd(getDateFormat().format(symbolInfo.getMaturityDate()));
                            } catch (Exception ex) {
                                log.error("error while convert maturityDate to marketDataResponse: {}", symbolInfo.getCode());
                            }
                            res.setB(symbolInfo.getUnderlyingSymbol());
                            res.setBs(SymbolTypeEnum.STOCK.name());
                            res.setIs(symbolInfo.getIssuerName());
                            res.setExp(symbolInfo.getExercisePrice());
                            res.setEr(symbolInfo.getExerciseRatio());
                            res.setDe(symbolInfo.getDelta());
                        }
                        if (symbolInfo.getType() == SymbolTypeEnum.FUTURES) {
                            try {
                                res.setMd(getDateFormat().format(symbolInfo.getMaturityDate()));
                                res.setFtd(getDateFormat().format(symbolInfo.getFirstTradingDate()));
                            } catch (Exception ex) {
                                log.error("error while convert maturityDate/firstTradingDate to marketDataResponse: {}", symbolInfo.getCode());
                            }
                            res.setB(symbolInfo.getBaseCode());
                            res.setBs(symbolInfo.getBaseCodeSecuritiesType());
                            res.setR(symbolInfo.getRefCode());
                        }
                    }

                    return res;
                }).collect(Collectors.toList());
        String fileName = conf.getSymbolStaticFile();
        File file = new File(fileName);
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8), true)) {
            out.print(objectMapper.writeValueAsString(list));
        } catch (FileNotFoundException | JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        String url1 = fileService.uploadFile(file, conf.getSymbolStaticBucket(), "market_data/" + fileName, false);
        log.info("URL market-data non-gzip: {}", url1);

        // upload with gzip
        fileName = conf.getSymbolStaticGzipFile();
        String url = null;
        try {
            url = fileService.uploadGzip(FileUtils.gzipFile(file), conf.getSymbolStaticBucket(), "market_data/" + fileName, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        log.info("URL market-data gzip: {}", url);
        log.info("______finish uploadMarketData");
    }

    private void saveSymbolDaily(Collection<SymbolInfo> symbolInfos) {
        List<SymbolDaily> symbolDailyList = symbolInfos.stream()
                .map(symbolInfo -> {
                    String date = getDateFormat().format(new Date());
                    SymbolDaily sb = new SymbolDaily();
                    sb.setId(symbolInfo.getCode() + "_" + date);
                    sb.setCode(symbolInfo.getCode());
                    sb.setChange(symbolInfo.getChange());
                    sb.setHigh(symbolInfo.getHigh());
                    try {
                        sb.setDate(getDateTimeFormat().parse(date + "120000"));
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                    sb.setLast(symbolInfo.getLast());
                    sb.setLow(symbolInfo.getLow());
                    sb.setOpen(symbolInfo.getOpen());
                    sb.setReferencePrice(symbolInfo.getReferencePrice());
                    if (sb.getLast() == null || sb.getLast() <= 0) {
                        sb.setLast(sb.getReferencePrice());
                    }
                    sb.setRate(symbolInfo.getRate());
                    sb.setRefCode(symbolInfo.getRefCode());
                    sb.setTradingValue(symbolInfo.getTradingValue());
                    sb.setTradingVolume(symbolInfo.getTradingVolume());
                    sb.setCreatedAt(new Date());
                    sb.setUpdatedAt(sb.getCreatedAt());
                    return sb;
                })
                .collect(Collectors.toList());
        this.symbolDailyRepository.saveAll(symbolDailyList);
        this.redisDao.saveToMap(Constants.REDIS_KEY_SYMBOL_DAILY, symbolDailyList, SymbolDaily::getCode);
    }

    private static SimpleDateFormat getDateFormat() {
        return new SimpleDateFormat("yyyyMMdd");
    }

    private static SimpleDateFormat getDateTimeFormat() {
        return new SimpleDateFormat("yyyyMMddHHmmss");
    }
}
