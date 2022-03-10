package com.difisoft.market.common;

import lombok.Data;

@Data
public class Conf {
    private IndexName indexName;
    private String symbolStaticFile = "symbol_static.json";
    private String symbolStaticGzipFile = "symbol_static.gzip";
    private String symbolStaticBucket = "resources";
    private com.difisoft.file.Conf fileConfig;

    @Data
    public static class IndexName {
        private String hnx = "HNX";
        private String upcom = "UPCOM";
        private String vn = "VN";
    }
}
