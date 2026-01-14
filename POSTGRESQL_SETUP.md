# PostgreSQL Setup Guide for market-common-v2

## Step 1: Create PostgreSQL Database

1. **Install PostgreSQL** (if not already installed):
   ```bash
   # macOS
   brew install postgresql
   brew services start postgresql
   
   # Ubuntu/Debian
   sudo apt-get install postgresql postgresql-contrib
   sudo systemctl start postgresql
   
   # Windows
   # Download from https://www.postgresql.org/download/windows/
   ```

2. **Create Database**:
   ```bash
   # Connect to PostgreSQL
   psql -U postgres
   
   # Create database
   CREATE DATABASE market_db;
   
   # Create user (optional)
   CREATE USER market_user WITH PASSWORD 'your_password';
   GRANT ALL PRIVILEGES ON DATABASE market_db TO market_user;
   
   # Exit psql
   \q
   ```

3. **Run Schema Script**:
   ```bash
   # Connect to the database
   psql -U postgres -d market_db
   
   # Run the schema file
   \i src/main/resources/schema.sql
   
   # Or from command line
   psql -U postgres -d market_db -f src/main/resources/schema.sql
   ```

## Step 2: Configure Application

1. **Copy configuration template**:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

2. **Update `application.properties`** with your database credentials:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/market_db
   spring.datasource.username=market_user
   spring.datasource.password=your_password
   ```

3. **Choose DDL strategy**:
   - `validate`: Validates schema on startup (recommended for production)
   - `update`: Updates schema automatically (use with caution)
   - `create`: Creates schema on startup (drops existing data)
   - `none`: No schema management (use when schema.sql is run manually)

## Step 3: Spring Data JPA Configuration

### Option A: Spring Boot Application

If you're using Spring Boot, the configuration is automatic. Just ensure:

1. `spring-boot-starter-data-jpa` dependency is included
2. PostgreSQL driver is in classpath
3. `application.properties` is configured

### Option B: Non-Spring Boot Application

You'll need to configure JPA manually. Example configuration:

```java
@Configuration
@EnableJpaRepositories(basePackages = "com.difisoft.market.common.repository")
public class JpaConfig {
    
    @Bean
    public DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl("jdbc:postgresql://localhost:5432/market_db");
        dataSource.setUsername("market_user");
        dataSource.setPassword("your_password");
        dataSource.setDriverClassName("org.postgresql.Driver");
        return dataSource;
    }
    
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource());
        em.setPackagesToScan("com.difisoft.market.model.v2.db");
        
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setDatabase(Database.POSTGRESQL);
        vendorAdapter.setShowSql(true);
        em.setJpaVendorAdapter(vendorAdapter);
        
        Properties properties = new Properties();
        properties.setProperty("hibernate.hbm2ddl.auto", "validate");
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        em.setJpaProperties(properties);
        
        return em;
    }
    
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(emf);
        return transactionManager;
    }
}
```

## Step 4: Verify Setup

1. **Test Connection**:
   ```java
   @Autowired
   private SymbolInfoRepository symbolInfoRepository;
   
   public void testConnection() {
       long count = symbolInfoRepository.count();
       System.out.println("SymbolInfo count: " + count);
   }
   ```

2. **Check Tables**:
   ```sql
   \dt  -- List all tables
   \d c_symbol_info  -- Describe table structure
   ```

## Schema Notes

- **JSONB Columns**: Complex objects (List<BidOfferItem>, List<IndexSession>, etc.) are stored as JSONB
- **Arrays**: List<String> in IndexStockList is stored as JSONB array
- **Enums**: Stored as VARCHAR with application-level validation
- **Indexes**: Created on frequently queried columns (date, code)

## Troubleshooting

### Connection Issues
- Verify PostgreSQL is running: `pg_isready`
- Check firewall settings
- Verify credentials in application.properties

### Schema Issues
- Ensure schema.sql ran successfully
- Check table existence: `SELECT * FROM information_schema.tables WHERE table_schema = 'public';`
- Verify column types match entity definitions

### JPA Issues
- Check entity package scanning: `em.setPackagesToScan("com.difisoft.market.model.v2.db")`
- Verify @Entity and @Table annotations
- Check Hibernate dialect configuration

## Migration from MongoDB

If you have existing MongoDB data:

1. Export data from MongoDB (use mongoexport or custom script)
2. Transform data format (JSON → SQL INSERT statements)
3. Import to PostgreSQL (use psql or COPY command)
4. Verify data integrity

Example export/import script structure:
```bash
# Export from MongoDB
mongoexport --db market_db --collection c_symbol_info --out symbol_info.json

# Transform and import to PostgreSQL
# (Use a custom script to convert JSON to SQL INSERT statements)
```

## Performance Tips

1. **Indexes**: Additional indexes can be created based on query patterns
2. **Connection Pooling**: Tune HikariCP settings based on load
3. **Batch Operations**: Use JpaBulkUtils for bulk inserts/updates
4. **JSONB Queries**: Use PostgreSQL JSONB operators for complex queries

## Next Steps

- Configure connection pooling
- Set up database backups
- Monitor query performance
- Consider read replicas for high-load scenarios
