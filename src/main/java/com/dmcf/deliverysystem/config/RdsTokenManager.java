package com.dmcf.deliverysystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.atomic.AtomicReference;

/**
 * AI Generated for QOL so I didnt have to keep refreshing token every 15mins, got annoying.
 * Simple token manager that runs AWS CLI command every 14 minutes.
 * Stores the token in memory for the datasource to use.
 */
@Component
@EnableScheduling
public class RdsTokenManager {

    @Value("${aws.rds.hostname}")
    private String hostname;

    @Value("${aws.rds.port:5432}")
    private int port;

    @Value("${aws.rds.username}")
    private String username;

    @Value("${aws.rds.region:us-east-1}")
    private String region;

    private final AtomicReference<String> currentToken = new AtomicReference<>();

    /**
     * Returns the current RDS auth token.
     * Use this as the database password.
     */
    public String getToken() {
        String token = currentToken.get();
        if (token == null) {
            refreshToken();
            token = currentToken.get();
        }
        return token;
    }

    /**
     * Runs AWS CLI to generate a fresh token every 14 minutes.
     */
    @Scheduled(fixedDelay = 840000) // 14 minutes
    public void refreshToken() {
        try {
            // Build the AWS CLI command
            String command = String.format(
                    "aws rds generate-db-auth-token --hostname %s --port %d --username %s --region %s",
                    hostname, port, username, region
            );

            // Execute the command
            Process process = Runtime.getRuntime().exec(new String[]{"sh", "-c", command});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String token = reader.readLine();
            reader.close();

            if (token != null && !token.isEmpty()) {
                currentToken.set(token);
                System.out.println("[RDS Token] Token refreshed at " + System.currentTimeMillis());
            } else {
                System.err.println("[RDS Token] Failed to generate token: empty response");
            }

        } catch (Exception e) {
            System.err.println("[RDS Token] Failed to refresh token: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
