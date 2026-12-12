package com.ebdp.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * Small forward-compatible schema repair for databases created before
 * technician verification was added to the User entity.
 */
@Component
public class DatabaseCompatibilityRunner implements ApplicationRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseCompatibilityRunner(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            boolean columnExists;
            try (ResultSet columns = metadata.getColumns(
                    connection.getCatalog(), connection.getSchema(), "users", "technician_verified")) {
                columnExists = columns.next();
            }

            if (!columnExists) {
                jdbcTemplate.execute(
                    "ALTER TABLE users ADD COLUMN technician_verified BOOLEAN DEFAULT FALSE"
                );
            }
        }

        jdbcTemplate.update(
            "UPDATE users SET technician_verified = FALSE WHERE technician_verified IS NULL"
        );
    }
}
