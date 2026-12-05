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
class JpaQuantityMeasurementStoreTest {

    @Mock
    private QuantityMeasurementJpaRepository jpaRepository;

    private JpaQuantityMeasurementStore store;

    @BeforeEach
    void setUp() {
        store = new JpaQuantityMeasurementStore(jpaRepository);
    }

    @Test
    void testSaveDelegatesToJpaRepository() {
        QuantityMeasurementEntity entity =
                new QuantityMeasurementEntity(3.0, "FEET", "CONVERSION", 36.0, "INCHES");
        when(jpaRepository.save(entity)).thenReturn(entity);

        QuantityMeasurementEntity saved = store.save(entity);

        assertSame(entity, saved);
        verify(jpaRepository).save(entity);
    }

    @Test
    void testFindAllDelegatesToJpaRepository() {
        QuantityMeasurementEntity e1 = new QuantityMeasurementEntity(1.0, "FEET");
        QuantityMeasurementEntity e2 = new QuantityMeasurementEntity(2.0, "YARDS");
        when(jpaRepository.findAll()).thenReturn(List.of(e1, e2));

        List<QuantityMeasurementEntity> results = store.findAll();

        assertEquals(2, results.size());
        assertSame(e1, results.get(0));
        assertSame(e2, results.get(1));
        verify(jpaRepository).findAll();
    }

    @Test
    void testFindByIdReturnsOptionalFromJpaRepository() {
        QuantityMeasurementEntity entity = new QuantityMeasurementEntity(5.0, "LITRE");
        when(jpaRepository.findById(entity.getId())).thenReturn(Optional.of(entity));
        when(jpaRepository.findById("missing")).thenReturn(Optional.empty());

        Optional<QuantityMeasurementEntity> found = store.findById(entity.getId());
        Optional<QuantityMeasurementEntity> missing = store.findById("missing");

        assertTrue(found.isPresent());
        assertSame(entity, found.get());
        assertTrue(missing.isEmpty());
        verify(jpaRepository).findById(entity.getId());
        verify(jpaRepository).findById("missing");
    }

    @Test
    void testDeleteAllDelegatesToJpaRepository() {
        store.deleteAll();
        verify(jpaRepository).deleteAll();
    }
}
