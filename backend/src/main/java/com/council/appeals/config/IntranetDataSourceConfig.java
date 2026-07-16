package com.council.appeals.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * intranet_db - the staff-side workflow datasource. Holds appeal status,
 * officer response and the auto-close bookkeeping. Completely separate
 * H2 instance from internet_db - they only ever talk to each other via
 * the SyncJob, never a shared transaction or a JOIN.
 */
@Configuration
@EnableJpaRepositories(
        basePackages = "com.council.appeals.intranet.repo",
        entityManagerFactoryRef = "intranetEntityManagerFactory",
        transactionManagerRef = "intranetTransactionManager"
)
public class IntranetDataSourceConfig {

    @Bean
    @ConfigurationProperties("app.datasource.intranet")
    public DataSourceProperties intranetDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource intranetDataSource() {
        return intranetDataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean intranetEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
        Map<String, Object> props = new HashMap<>();
        props.put("hibernate.hbm2ddl.auto", "update");
        return builder
                .dataSource(intranetDataSource())
                .packages("com.council.appeals.intranet.entity")
                .persistenceUnit("intranet")
                .properties(props)
                .build();
    }

    @Bean
    public PlatformTransactionManager intranetTransactionManager(
            @Qualifier("intranetEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
