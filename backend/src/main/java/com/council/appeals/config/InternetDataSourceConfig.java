package com.council.appeals.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * internet_db - the public-facing datasource. Marked @Primary purely so
 * Spring Boot has an unambiguous default DataSource bean; it has no
 * special status otherwise. Raw customer appeals live here only.
 */
@Configuration
@EnableJpaRepositories(
        basePackages = "com.council.appeals.internet.repo",
        entityManagerFactoryRef = "internetEntityManagerFactory",
        transactionManagerRef = "internetTransactionManager"
)
public class InternetDataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.internet")
    public DataSourceProperties internetDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource internetDataSource() {
        return internetDataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean internetEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
        Map<String, Object> props = new HashMap<>();
        props.put("hibernate.hbm2ddl.auto", "update");
        return builder
                .dataSource(internetDataSource())
                .packages("com.council.appeals.internet.entity")
                .persistenceUnit("internet")
                .properties(props)
                .build();
    }

    @Bean
    @Primary
    public PlatformTransactionManager internetTransactionManager(
            @Qualifier("internetEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
