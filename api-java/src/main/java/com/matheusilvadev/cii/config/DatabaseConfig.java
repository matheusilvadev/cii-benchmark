package com.matheusilvadev.cii.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.postgres.PostgresPlugin;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;

public class DatabaseConfig {

    public static Jdbi initializeJdbi() {
        String dbUrl = System.getenv("DB_URL") != null ? System.getenv("DB_URL") : "jdbc:postgresql://localhost:5432/carteira_db";
        String dbUser = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "benchmark_user";
        String dbPass = System.getenv("DB_PASS") != null ? System.getenv("DB_PASS") : "benchmark_pass";

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(dbUrl);
        hikariConfig.setUsername(dbUser);
        hikariConfig.setPassword(dbPass);

        hikariConfig.setMaximumPoolSize(100);
        hikariConfig.setMinimumIdle(20);
        hikariConfig.setConnectionTimeout(5000);
        hikariConfig.setIdleTimeout(600000);

        HikariDataSource dataSource = new HikariDataSource(hikariConfig);

        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        return Jdbi.create(dataSource)
                .installPlugin(new PostgresPlugin())
                .installPlugin(new SqlObjectPlugin());

    }
}
