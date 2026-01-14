package com.difisoft.market.common.utils;

import com.difisoft.market.model.v2.db.MappingMongo;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;
import java.util.Map;

public class JpaBulkUtils {

    /**
     * Bulk update/upsert operation for JPA entities.
     * Updates existing entities or inserts new ones if they don't exist.
     * 
     * @param entityManager The EntityManager to use for database operations
     * @param batchSize Number of entities to process before flushing
     * @param dataList List of entities to update/insert
     * @param clazz The entity class
     * @param <E> Entity type extending MappingMongo
     */
    public static <E extends MappingMongo> void updateInBulk(EntityManager entityManager, int batchSize, List<E> dataList, Class<E> clazz) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        
        EntityTransaction transaction = entityManager.getTransaction();
        boolean transactionStarted = false;
        try {
            if (!transaction.isActive()) {
                transaction.begin();
                transactionStarted = true;
            }
            
            int count = 0;
            
            for (E entity : dataList) {
                E existingEntity = entityManager.find(clazz, entity.getId());
                
                if (existingEntity != null) {
                    // Update existing entity - merge will update all fields
                    entityManager.merge(entity);
                } else {
                    // Insert new entity
                    entityManager.persist(entity);
                }
                
                count++;
                if (count == batchSize) {
                    entityManager.flush();
                    entityManager.clear();
                    count = 0;
                }
            }
            
            if (count > 0) {
                entityManager.flush();
                entityManager.clear();
            }
            
            if (transactionStarted) {
                transaction.commit();
            }
        } catch (Exception e) {
            if (transactionStarted && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error during bulk update", e);
        }
    }

    /**
     * Bulk insert operation for JPA entities.
     * 
     * @param entityManager The EntityManager to use for database operations
     * @param batchSize Number of entities to process before flushing
     * @param dataList List of entities to insert
     * @param clazz The entity class
     * @param <E> Entity type extending MappingMongo
     */
    public static <E extends MappingMongo> void insertInBulk(EntityManager entityManager, int batchSize, List<E> dataList, Class<E> clazz) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        
        EntityTransaction transaction = entityManager.getTransaction();
        boolean transactionStarted = false;
        try {
            if (!transaction.isActive()) {
                transaction.begin();
                transactionStarted = true;
            }
            
            int count = 0;
            
            for (E entity : dataList) {
                entityManager.persist(entity);
                count++;
                
                if (count == batchSize) {
                    entityManager.flush();
                    entityManager.clear();
                    count = 0;
                }
            }
            
            if (count > 0) {
                entityManager.flush();
                entityManager.clear();
            }
            
            if (transactionStarted) {
                transaction.commit();
            }
        } catch (Exception e) {
            if (transactionStarted && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Error during bulk insert", e);
        }
    }
}
