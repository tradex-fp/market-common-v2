package com.difisoft.market.common.redis;

import com.difisoft.redis.DeEncoding;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

public class ListQuoteMeta extends ArrayList<QuotePartition> implements DeEncoding {
    private static final String delimiter = ";";
    @Override
    public String enode() {
        return this.stream().filter(Objects::nonNull).map(QuotePartition::enode).collect(Collectors.joining(delimiter));
    }

    @Override
    public void decode(String s) {
        String[] parts = s.split(delimiter);
        for (String part : parts) {
            if (part == null || part.trim().isEmpty()) {
                continue;
            }
            QuotePartition partition = new QuotePartition();
            partition.decode(part);
            this.add(partition);
        }
    }
}
