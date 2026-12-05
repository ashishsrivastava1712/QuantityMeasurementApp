package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class IQuantityMeasurementRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void testRepositoryContractWithCacheImplementation() {
        String storageFile = tempDir.resolve("contract-cache.dat").toString();
        IQuantityMeasurementRepository repository =
                QuantityMeasurementCacheRepository.createForTesting(storageFile);

        verifyRepositoryContract(repository);
    }

    @Test
    void testRepositoryContractWithJdbcDatabaseImplementation() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl(
                "jdbc:h2:mem:contract_db_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");

        IQuantityMeasurementRepository repository =
                new QuantityMeasurementDatabaseRepository(dataSource);

        verifyRepositoryContract(repository);
    }

    private void verifyRepositoryContract(IQuantityMeasurementRepository repository) {
        repository.clear();
        assertTrue(repository.findAll().isEmpty());

        QuantityMeasurementEntity conversion = new QuantityMeasurementEntity(
                2.0, "FEET", "CONVERSION", 24.0, "INCHES");
        QuantityMeasurementEntity addition = new QuantityMeasurementEntity(
                1.0, "KILOGRAM", 500.0, "GRAM", "ADD", 1.5, "KILOGRAM");
        QuantityMeasurementEntity errorRecord = new QuantityMeasurementEntity(
                10.0, "CELSIUS", 5.0, "CELSIUS", "ADD",
                "Temperature does not support add operation");

        repository.save(conversion);
        repository.save(addition);
        repository.save(errorRecord);

        List<QuantityMeasurementEntity> all = repository.findAll();
        assertEquals(3, all.size());

        QuantityMeasurementEntity foundConversion = repository.findById(conversion.getId());
        assertNotNull(foundConversion);
        assertEquals(24.0, foundConversion.getResult(), 1e-6);
        assertEquals("INCHES", foundConversion.getResultUnit());
        assertTrue(foundConversion.isSuccessful());

        QuantityMeasurementEntity foundError = repository.findById(errorRecord.getId());
        assertNotNull(foundError);
        assertFalse(foundError.isSuccessful());
        assertEquals("Temperature does not support add operation",
                foundError.getErrorMessage());

        assertNull(repository.findById("non-existent-id"));
        assertNull(repository.findById(null));

        repository.clear();
        assertTrue(repository.findAll().isEmpty());
    }
}
