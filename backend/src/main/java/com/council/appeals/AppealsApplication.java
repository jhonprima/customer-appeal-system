package com.council.appeals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point.
 *
 * This app deliberately runs TWO separate datasources (internet_db and
 * intranet_db) - see config/InternetDataSourceConfig and
 * config/IntranetDataSourceConfig. They are wired as two independent
 * JPA "persistence units", each with its own EntityManagerFactory and
 * TransactionManager. Entities/repositories are split into
 * internet.* and intranet.* packages so each config can scan only its
 * own package.
 */
@SpringBootApplication
@EnableScheduling
public class AppealsApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppealsApplication.class, args);
    }
}
