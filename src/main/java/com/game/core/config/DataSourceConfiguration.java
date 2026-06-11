package com.game.core.config;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.net.URI;

@Configuration
public class DataSourceConfiguration {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties properties) {
        String databaseUrl = firstNonBlank(System.getenv("DATABASE_URL"), System.getenv("DATABASE_PUBLIC_URL"));
        if (databaseUrl != null) {
            applyDatabaseUrl(properties, databaseUrl);
            return properties.initializeDataSourceBuilder().build();
        }

        String host = firstNonBlank(System.getenv("DB_HOST"), System.getenv("PGHOST"), "localhost");
        String port = firstNonBlank(System.getenv("DB_PORT"), System.getenv("PGPORT"), "5432");
        String name = firstNonBlank(System.getenv("DB_NAME"), System.getenv("PGDATABASE"), "gamehub");
        String user = firstNonBlank(System.getenv("DB_USERNAME"), System.getenv("PGUSER"), "postgres");
        String password = firstNonBlank(System.getenv("DB_PASSWORD"), System.getenv("PGPASSWORD"), "");
        String sslMode = firstNonBlank(System.getenv("DB_SSLMODE"), "require");

        properties.setUrl("jdbc:postgresql://" + host + ":" + port + "/" + name + "?sslmode=" + sslMode);
        properties.setUsername(user);
        properties.setPassword(password);
        properties.setDriverClassName("org.postgresql.Driver");

        return properties.initializeDataSourceBuilder().build();
    }

    private static void applyDatabaseUrl(DataSourceProperties properties, String databaseUrl) {
        try {
            String normalized = databaseUrl.replace("postgres://", "postgresql://");
            URI uri = new URI(normalized);

            String userInfo = uri.getUserInfo();
            if (userInfo != null && userInfo.contains(":")) {
                String[] parts = userInfo.split(":", 2);
                properties.setUsername(parts[0]);
                properties.setPassword(parts[1]);
            }

            String path = uri.getPath();
            if (path != null && path.startsWith("/")) {
                path = path.substring(1);
            }

            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String query = uri.getQuery();
            String jdbcQuery = (query != null && !query.isBlank()) ? query : "sslmode=require";
            properties.setUrl("jdbc:postgresql://" + uri.getHost() + ":" + port + "/" + path + "?" + jdbcQuery);
            properties.setDriverClassName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new IllegalStateException("DATABASE_URL invalida: " + databaseUrl, e);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank() && !value.contains("${")) {
                return value.trim();
            }
        }
        return null;
    }
}
