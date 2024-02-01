package com.difisoft.market.common.utils;

import com.difisoft.market.model.v2.db.MappingMongo;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;
import java.util.Map;

public class MongoBulkUtils {


    public static <E extends MappingMongo> void updateInBulk(MongoTemplate mongoTemplate, int batchSize, List<E> dataList, Class<E> clazz) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, clazz);
        int count = 0;

        for (int i = 0; i < dataList.size(); i++) {
            MappingMongo mappingMongo = dataList.get(i);
            Map<String, Object> map = mappingMongo.toMapUpdate();
            Query query = new Query();
            Criteria criteria = Criteria.where("_id").is(mappingMongo.getId());
            query.addCriteria(criteria);
            Update update = new Update();
            map.forEach((key, value) -> update.set(key, value));
            bulkOps.upsert(query, update);
            count++;
            if (count == batchSize) {
                bulkOps.execute();
                count = 0;
            }
        }
        if (count > 0) {
            bulkOps.execute();
        }
    }

    public static <E extends MappingMongo> void insertInBulk(MongoTemplate mongoTemplate, int batchSize, List<E> dataList, Class<E> clazz) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, clazz);
        int count = 0;

        for (int i = 0; i < dataList.size(); i++) {
            MappingMongo mappingMongo = dataList.get(i);
            bulkOps.insert(mappingMongo);
            count++;
            if (count == batchSize) {
                bulkOps.execute();
                bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, clazz);
                count = 0;
            }
        }
        if (count > 0) {
            bulkOps.execute();
        }
    }
}
