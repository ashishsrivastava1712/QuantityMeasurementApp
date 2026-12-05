package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuantityMeasurementJpaRepositoryAdapterTest {

    @Mock
    private QuantityMeasurementJpaRepository jpaRepository;

    private QuantityMeasurementJpaRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new QuantityMeasurementJpaRepositoryAdapter(jpaRepository);
    }

    @Test
    void testImplementsRepositoryInterface() {
        assertInstanceOf(IQuantityMeasurementRepository.class, adapter);
    }

    @Test
    void testSaveDelegatesToJpaRepository() {
        QuantityMeasurementEntity entity =
                new QuantityMeasurementEntity(1.0, "KILOGRAM", "CONVERSION", 1000.0, "GRAM");

        adapter.save(entity);

        verify(jpaRepository).save(entity);
    }

    @Test
    void testFindAllDelegatesToJpaRepository() {
        QuantityMeasurementEntity e1 = new QuantityMeasurementEntity(1.0, "FEET");
        QuantityMeasurementEntity e2 = new QuantityMeasurementEntity(12.0, "INCHES");
        when(jpaRepository.findAll()).thenReturn(List.of(e1, e2));

        List<QuantityMeasurementEntity> result = adapter.findAll();

        assertEquals(2, result.size());
        assertSame(e1, result.get(0));
        assertSame(e2, result.get(1));
        verify(jpaRepository).findAll();
    }

    @Test
    void testFindByIdReturnsEntityWhenPresent() {
        QuantityMeasurementEntity entity = new QuantityMeasurementEntity(100.0, "CELSIUS");
        when(jpaRepository.findById(entity.getId())).thenReturn(Optional.of(entity));

        QuantityMeasurementEntity result = adapter.findById(entity.getId());

        assertSame(entity, result);
        verify(jpaRepository).findById(entity.getId());
    }

    @Test
    void testFindByIdReturnsNullWhenAbsent() {
        when(jpaRepository.findById("unknown-id")).thenReturn(Optional.empty());

        assertNull(adapter.findById("unknown-id"));
        verify(jpaRepository).findById("unknown-id");
    }

    @Test
    void testClearDelegatesToDeleteAll() {
        adapter.clear();
        verify(jpaRepository).deleteAll();
    }
}
