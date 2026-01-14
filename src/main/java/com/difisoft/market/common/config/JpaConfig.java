package com.difisoft.market.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Spring Data JPA Configuration (Optional)
 * 
 * This configuration enables JPA repositories for market-common-v2.
 * 
 * Usage:
 * - For Spring Boot applications: This class is optional. Spring Boot will
 *   auto-configure JPA if spring-boot-starter-data-jpa is on the classpath.
 *   You can remove this class or keep it for explicit package scanning.
 * 
 * - For non-Spring Boot applications: Include this class and ensure you have
 *   configured:
 *   - DataSource bean
 *   - EntityManagerFactory bean  
 *   - TransactionManager bean
 *   - Or use a persistence.xml file
 * 
 * To use this configuration:
 * 1. Ensure spring-data-jpa dependency is included (already in pom.xml)
 * 2. Configure DataSource and EntityManagerFactory in your application context
 * 3. This class will enable repository scanning
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "com.difisoft.market.common.repository"
)
public class JpaConfig {
    // Spring Boot will auto-configure the rest
    // For non-Spring Boot, configure DataSource, EntityManagerFactory, 
    // and TransactionManager beans in your application context
}
