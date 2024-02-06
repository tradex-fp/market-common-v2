package com.difisoft.market.common.redis;

import com.difisoft.redis.DeEncoding;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
public class ListQuoteMeta extends ArrayList<QuotePartition> implements DeEncoding {
    private static final String delimiter = ";";
    /**
     * this params is for caching calculation. no save to redis
     */
    private int migrateDefaultPartitionCycle = 0;

    public int increaseCycle() {
        return this.migrateDefaultPartitionCycle++;
    }

    public void resetCycle() {
        this.migrateDefaultPartitionCycle = 0;
    }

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
