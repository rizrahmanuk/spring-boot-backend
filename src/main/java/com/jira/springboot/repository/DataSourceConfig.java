package com.jira.springboot.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration // Indicates that this class contains Spring configuration
public class DataSourceConfig {

    @Value("${spring.datasource.url}") // Injects the datasource URL from application.properties
    private String url;

    @Value("${spring.datasource.username}") // Injects the datasource username from application.properties
    private String username;

    @Value("${spring.datasource.password}") // Injects the datasource password from application.properties
    private String password;

    @Value("${spring.datasource.driver-class-name}") // Injects the datasource driver class name from application.properties
    private String driverClassName;

    @Bean // Defines this method as a Spring bean for DataSource
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(driverClassName); // Sets the driver class name for the DataSource
        dataSource.setUrl(url); // Sets the URL for the DataSource
        dataSource.setUsername(username); // Sets the username for the DataSource
        dataSource.setPassword(password); // Sets the password for the DataSource

        int maxRetries = 3; // Maximum number of retry attempts
        int retryCount = 0; // Counter for retry attempts
        while (retryCount < maxRetries) { // Loop to retry connection attempts
            try {
                dataSource.getConnection().isValid(1); // Check if connection is valid with a 1-second timeout
                return dataSource; // Return the configured DataSource if the connection is successful
            } catch (Exception e) { // Catch any exceptions during the connection attempt
                retryCount++; // Increment the retry counter
                System.err.println("Failed to configure DataSource. Attempt " + retryCount + " of " + maxRetries); // Log the retry attempt
                try {
                    Thread.sleep(2000); // Wait for 2 seconds before retrying
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt(); // Restore the interrupted status
                }
            }
        }
        throw new RuntimeException("Failed to configure DataSource after " + maxRetries + " attempts."); // Throw an exception if all retries fail
    }
}
