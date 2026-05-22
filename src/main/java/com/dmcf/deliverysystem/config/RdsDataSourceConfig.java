package com.dmcf.deliverysystem.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * AI Generated for QOL so I didnt have to keep refreshing token every 15mins, got annoying.
 * Configures a datasource that uses RDS IAM authentication with automatic token refresh.
 */
@Configuration
public class RdsDataSourceConfig {

    @Value("${aws.rds.hostname}")
    private String rdsHostname;

    @Value("${aws.rds.port:5432}")
    private int rdsPort;

    @Value("${aws.rds.username}")
    private String rdsUsername;

    @Value("${aws.rds.database:postgres}")
    private String rdsDatabase;

    @Value("${spring.datasource.hikari.maximum-pool-size:10}")
    private int maxPoolSize;

    @Autowired
    private RdsTokenManager tokenManager;

    @Bean
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();

        // Build JDBC URL for PostgreSQL
        String jdbcUrl = String.format(
                "jdbc:postgresql://%s:%d/%s",
                rdsHostname,
                rdsPort,
                rdsDatabase
        );

        config.setJdbcUrl(jdbcUrl);
        config.setUsername(rdsUsername);
        config.setPassword(tokenManager.getToken());
        config.setMaximumPoolSize(maxPoolSize);

        // SSL is required for RDS IAM authentication
        config.addDataSourceProperty("sslmode", "require");

        // Connection test query
        config.setConnectionTestQuery("SELECT 1");

        // Set connection timeout
        config.setConnectionTimeout(30000);

        HikariDataSource dataSource = new HikariDataSource(config);

        return dataSource;
    }
}
