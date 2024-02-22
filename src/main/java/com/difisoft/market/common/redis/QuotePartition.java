package com.difisoft.market.common.redis;

import com.difisoft.market.model.v2.db.SymbolQuote;
import com.difisoft.redis.DeEncoding;
import lombok.Data;

import java.util.*;

@Data
public class QuotePartition implements DeEncoding {
    private int partition;
    private long fromVolume;
    private long toVolume;
    private long totalItems;
    /**
     * this field is for processing data only. not store in redis
     */
    private SortedSet<SymbolQuote> quotes = new TreeSet<>();

    @Override
    public String enode() {
        return String.format("%d|%d|%d|%d", this.partition, this.fromVolume, this.toVolume, this.totalItems);
    }

    public QuotePartition() {

    }

    public QuotePartition(int partitionIndex, QuotePartition partition) {
        this.partition = partitionIndex;
        this.fromVolume = partition.fromVolume;
        this.toVolume = partition.toVolume;
        this.totalItems = partition.totalItems;
        this.quotes.addAll(partition.quotes);
    }

    public QuotePartition(int partitionIndex, QuotePartition partition, int minimumSize) {
        this.partition = partitionIndex;
        if (partition.getQuotes().size() <= minimumSize * 2) {
            this.fromVolume = partition.fromVolume;
            this.toVolume = partition.toVolume;
            this.totalItems = partition.totalItems;
            this.quotes.addAll(partition.quotes);
            partition.quotes.clear();
        } else {
            Iterator<SymbolQuote> it = partition.getQuotes().iterator();
            for (int i = 0; i < minimumSize; i++) {
                this.add(it.next());
                it.remove();
            }
        }
        if (partition.getQuotes().isEmpty()) {
            partition.setFromVolume(this.getToVolume() + 1);
            partition.setToVolume(this.getToVolume() + 1);
            partition.setTotalItems(0);
        } else {
            partition.reCalculateByQuote();
        }
    }

    public void reCalculateByQuote() {
        this.fromVolume = 0;
        this.toVolume = 0;
        this.getQuotes().forEach(it -> {
            if (this.fromVolume == 0 || this.fromVolume > it.getTradingVolume()) {
                this.fromVolume = it.getTradingVolume();
            }
            if (this.toVolume == 0 || this.toVolume < it.getTradingVolume()) {
                this.toVolume = it.getTradingVolume();
            }
        });
        this.totalItems = this.quotes.size();
    }

    public QuotePartition(int partition) {
        this.partition = partition;
    }

    public void add(SymbolQuote quote) {
        if (this.quotes.isEmpty()) {
            this.fromVolume = quote.getTradingVolume();
            this.toVolume = quote.getTradingVolume();
        } else if (this.fromVolume > quote.getTradingVolume()) {
            this.fromVolume = quote.getTradingVolume();
        }
        if (this.toVolume < quote.getTradingVolume()) {
            this.toVolume = quote.getTradingVolume();
        }
        this.quotes.add(quote);
        this.totalItems = this.quotes.size();
    }


    @Override
    public void decode(String s) {
        String[] parts = s.split("\\|");
        if (parts.length == 4) {
            try {
                this.partition = Integer.parseInt(parts[0]);
            } catch (Exception e) {
                throw new IllegalArgumentException(s + ":" + e.getMessage());
            }
            try {
                this.fromVolume = Long.parseLong(parts[1]);
            } catch (Exception e) {
                throw new IllegalArgumentException(s + ":" + e.getMessage());
            }
            try {
                this.toVolume = Long.parseLong(parts[2]);
            } catch (Exception e) {
                throw new IllegalArgumentException(s + ":" + e.getMessage());
            }
            try {
                this.totalItems = Long.parseLong(parts[3]);
            } catch (Exception e) {
                throw new IllegalArgumentException(s + ":" + e.getMessage());
            }
            return;
        }
        throw new IllegalArgumentException(s);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuotePartition partition1 = (QuotePartition) o;
        return partition == partition1.partition;
    }

    @Override
    public int hashCode() {
        return partition;
    }
}
