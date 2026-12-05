package com.quantitymeasurement.config;

import com.quantitymeasurement.repository.IQuantityMeasurementRepository;
import com.quantitymeasurement.repository.QuantityMeasurementCacheRepository;
import com.quantitymeasurement.repository.QuantityMeasurementDatabaseRepository;
import com.quantitymeasurement.repository.QuantityMeasurementJpaRepository;
import com.quantitymeasurement.repository.QuantityMeasurementJpaRepositoryAdapter;
import com.quantitymeasurement.service.IQuantityMeasurementService;
import com.quantitymeasurement.service.QuantityMeasurementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RepositoryConfigurationTest {

    private RepositoryConfiguration configuration;

    @Mock
    private QuantityMeasurementJpaRepository jpaRepository;

    @BeforeEach
    void setUp() {
        configuration = new RepositoryConfiguration();
    }

    private DataSource createH2DataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:repo_cfg_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    @Test
    void testJpaRepositorySelection() {
        IQuantityMeasurementRepository repo =
                configuration.quantityMeasurementRepository(null, jpaRepository, "JPA");

        assertNotNull(repo);
        assertInstanceOf(QuantityMeasurementJpaRepositoryAdapter.class, repo);
    }

    @Test
    void testJpaRepositorySelectionIsTrimmedAndCaseInsensitive() {
        IQuantityMeasurementRepository repo =
                configuration.quantityMeasurementRepository(null, jpaRepository, "  jpa  ");

        assertInstanceOf(QuantityMeasurementJpaRepositoryAdapter.class, repo);
    }

    @Test
    void testCacheRepositorySelection() {
        IQuantityMeasurementRepository repo =
                configuration.quantityMeasurementRepository(null, jpaRepository, "CACHE");

        assertInstanceOf(QuantityMeasurementCacheRepository.class, repo);
        assertSame(QuantityMeasurementCacheRepository.getInstance(), repo);
    }

    @Test
    void testDatabaseRepositorySelection() {
        DataSource h2 = createH2DataSource();

        IQuantityMeasurementRepository repo =
                configuration.quantityMeasurementRepository(h2, jpaRepository, "database");

        assertNotNull(repo);
        assertInstanceOf(QuantityMeasurementDatabaseRepository.class, repo);
    }

    @Test
    void testUnsupportedRepositoryTypeThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> configuration.quantityMeasurementRepository(null, jpaRepository, "REDIS")
        );
        assertTrue(ex.getMessage().contains("Unsupported repository type"));
    }

    @Test
    void testQuantityMeasurementServiceBeanCreation() {
        IQuantityMeasurementRepository repo =
                configuration.quantityMeasurementRepository(null, jpaRepository, "JPA");

        IQuantityMeasurementService service =
                configuration.quantityMeasurementService(repo);

        assertNotNull(service);
        assertInstanceOf(QuantityMeasurementServiceImpl.class, service);
    }
}
