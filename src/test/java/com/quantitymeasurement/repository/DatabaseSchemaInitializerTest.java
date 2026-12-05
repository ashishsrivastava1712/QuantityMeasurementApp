package com.quantitymeasurement.repository;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DatabaseSchemaInitializerTest {

    private DataSource createH2DataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl(
                "jdbc:h2:mem:schema_init_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    @Test
    void testConstructorRejectsNullDataSource() {
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> new DatabaseSchemaInitializer(null)
        );
        assertEquals("DataSource cannot be null", ex.getMessage());
    }

    @Test
    void testInitializeSchemaCreatesQuantityMeasurementsTable() throws Exception {
        DataSource dataSource = createH2DataSource();
        DatabaseSchemaInitializer initializer = new DatabaseSchemaInitializer(dataSource);

        initializer.initializeSchema();

        try (Connection connection = dataSource.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.executeUpdate("""
                    INSERT INTO quantity_measurements
                    (id, `first_value`, first_unit, operation, `result`, result_unit)
                    VALUES ('id-1', 1.0, 'FEET', 'CONVERSION', 12.0, 'INCHES')
                    """);

            try (ResultSet rs = stmt.executeQuery(
                    "SELECT id, `first_value`, first_unit, `result`, result_unit "
                            + "FROM quantity_measurements WHERE id = 'id-1'")) {
                assertTrue(rs.next());
                assertEquals("id-1", rs.getString("id"));
                assertEquals(1.0, rs.getDouble("first_value"));
                assertEquals("FEET", rs.getString("first_unit"));
                assertEquals(12.0, rs.getDouble("result"));
                assertEquals("INCHES", rs.getString("result_unit"));
            }
        }
    }

    @Test
    void testInitializeSchemaIsIdempotent() {
        DataSource dataSource = createH2DataSource();
        DatabaseSchemaInitializer initializer = new DatabaseSchemaInitializer(dataSource);

        assertDoesNotThrow(initializer::initializeSchema);
        assertDoesNotThrow(initializer::initializeSchema);
    }

    @Test
    void testInitializeSchemaWrapsSqlExceptionInIllegalStateException() throws Exception {
        DataSource failingDataSource = mock(DataSource.class);
        when(failingDataSource.getConnection())
                .thenThrow(new SQLException("Connection refused"));

        DatabaseSchemaInitializer initializer =
                new DatabaseSchemaInitializer(failingDataSource);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                initializer::initializeSchema
        );
        assertEquals("Unable to initialize measurement database schema", ex.getMessage());
        assertInstanceOf(SQLException.class, ex.getCause());
    }
}
