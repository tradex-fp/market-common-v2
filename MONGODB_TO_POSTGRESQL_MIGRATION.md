# MongoDB to PostgreSQL Migration

## ✅ Completed Changes in market-common-v2

### 1. Dependencies Updated
- **Removed**: `spring-data-mongodb` (version 3.3.2)
- **Added**: 
  - `spring-data-jpa` (version 2.6.2)
  - `postgresql` JDBC driver (version 42.5.4)
  - `hibernate-core` (version 5.6.15.Final)

### 2. Repository Interfaces Updated (12 repositories)
All repositories changed from `MongoRepository` to `JpaRepository`:
- `SymbolInfoRepository`
- `ThemeRepository`
- `ForeignerDailyRepository`
- `IndexListRepository`
- `SymbolDailyRepository`
- `SymbolNameRepository`
- `SymbolInfoOddLotRepository`
- `SymbolInfoRollerRepository`
- `SymbolPreviousRepository`
- `IndexStockListRepository`
- `ThemeIndexRepository`
- `FuturesCodeMappingRepository`

### 3. Query Annotations Converted
MongoDB queries converted to JPQL:
- `ForeignerDailyRepository`: `{'date': {$gte: ?0 , $lte: ?1}}` → `SELECT f FROM ForeignerDaily f WHERE f.date >= ?1 AND f.date <= ?2`
- `SymbolDailyRepository`: Multiple queries converted to JPQL
- `ThemeIndexRepository`: Date range query converted to JPQL

### 4. Utility Classes
- **Removed**: `MongoBulkUtils.java`
- **Created**: `JpaBulkUtils.java` with equivalent functionality using `EntityManager`

### 5. Code Updates
- `MarketInit.java`: Changed `insert()` calls to `save()` (JPA method)

## ⚠️ Important: Entity Model Updates Required

The entity classes are in the **market-model** project and still use MongoDB annotations. You need to update them:

### Required Changes in market-model:

1. **Replace MongoDB annotations with JPA annotations:**
   - `@Document(collection = "...")` → `@Entity` and `@Table(name = "...")`
   - `@Id` from `org.springframework.data.annotation.Id` → `@Id` from `javax.persistence.Id`
   - Add `@GeneratedValue` if needed for auto-generated IDs

2. **Update entity classes:**
   - All entities in `com.difisoft.market.model.v2.db` package
   - Examples: `SymbolInfo`, `SymbolDaily`, `Theme`, `IndexList`, etc.

3. **Example migration pattern:**
   ```java
   // Before (MongoDB)
   @Document(collection = "c_symbol_info")
   public class SymbolInfo implements MappingMongo {
       @Id
       protected String code;
       // ...
   }
   
   // After (JPA/PostgreSQL)
   @Entity
   @Table(name = "c_symbol_info")
   public class SymbolInfo implements MappingMongo {
       @Id
       @Column(name = "code")
       protected String code;
       // ...
   }
   ```

## Configuration Required

### Application Properties
You'll need to configure PostgreSQL connection in your application:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/your_database
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

## Migration Notes

- The `MappingMongo` interface can remain as-is (it's just a marker interface)
- All repository method signatures remain compatible (JpaRepository extends the same base interfaces)
- Bulk operations now use JPA's EntityManager instead of MongoTemplate
- Transaction management is handled explicitly in `JpaBulkUtils`

## Next Steps

1. **Update market-model entities** with JPA annotations
2. **Create PostgreSQL database schema** (tables matching the entity structure)
3. **Migrate data** from MongoDB to PostgreSQL (if needed)
4. **Update application configuration** with PostgreSQL connection details
5. **Test** all repository operations

## Testing

After updating the entities in market-model, you can test the migration:

```bash
cd market-common-v2
mvn clean test
```
