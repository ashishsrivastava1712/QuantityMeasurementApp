package com.quantitymeasurement.service;

import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.exception.QuantityMeasurementException;
import com.quantitymeasurement.repository.IQuantityMeasurementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IQuantityMeasurementServiceTest {

    private static final double EPSILON = 1e-6;

    @Mock
    private IQuantityMeasurementRepository repository;

    private IQuantityMeasurementService service;

    @BeforeEach
    void setUp() {
        service = new QuantityMeasurementServiceImpl(repository);
    }

    @Test
    void testConstructorRejectsNullRepository() {
        assertThrows(NullPointerException.class,
                () -> new QuantityMeasurementServiceImpl(null));
    }

    @Test
    void testConvertAcrossAllMeasurementCategories() {
        QuantityMeasurementEntity length =
                service.convert(new QuantityDTO(2.0, "YARDS"), "FEET");
        assertEquals(6.0, length.getResult(), EPSILON);
        assertEquals("CONVERSION", length.getOperation());
        assertEquals("FEET", length.getResultUnit());

        QuantityMeasurementEntity weight =
                service.convert(new QuantityDTO(2.5, "KILOGRAM"), "GRAM");
        assertEquals(2500.0, weight.getResult(), EPSILON);

        QuantityMeasurementEntity volume =
                service.convert(new QuantityDTO(1.0, "GALLON"), "LITRE");
        assertEquals(3.78541, volume.getResult(), EPSILON);

        QuantityMeasurementEntity temp =
                service.convert(new QuantityDTO(100.0, "CELSIUS"), "FAHRENHEIT");
        assertEquals(212.0, temp.getResult(), EPSILON);

        verify(repository, times(4)).save(any(QuantityMeasurementEntity.class));
    }

    @Test
    void testCompareEqualAndUnequalIncludingTemperature() {
        QuantityMeasurementEntity equalTemp = service.compare(
                new QuantityDTO(0.0, "CELSIUS"),
                new QuantityDTO(32.0, "FAHRENHEIT")
        );
        assertEquals(1.0, equalTemp.getResult());
        assertEquals("BOOLEAN", equalTemp.getResultUnit());
        assertEquals("COMPARE", equalTemp.getOperation());

        QuantityMeasurementEntity unequalLength = service.compare(
                new QuantityDTO(1.0, "FEET"),
                new QuantityDTO(10.0, "INCHES")
        );
        assertEquals(0.0, unequalLength.getResult());
        assertEquals("BOOLEAN", unequalLength.getResultUnit());

        verify(repository, times(2)).save(any(QuantityMeasurementEntity.class));
    }

    @Test
    void testCalculateAddSubtractDivideCaseInsensitive() {
        QuantityMeasurementEntity added = service.calculate(
                new QuantityDTO(1.0, "LITRE"),
                new QuantityDTO(500.0, "MILLILITRE"),
                " add "
        );
        assertEquals(1.5, added.getResult(), EPSILON);
        assertEquals("ADD", added.getOperation());
        assertEquals("LITRE", added.getResultUnit());

        QuantityMeasurementEntity subtracted = service.calculate(
                new QuantityDTO(2.0, "KILOGRAM"),
                new QuantityDTO(500.0, "GRAM"),
                "subtract"
        );
        assertEquals(1.5, subtracted.getResult(), EPSILON);
        assertEquals("SUBTRACT", subtracted.getOperation());
        assertEquals("KILOGRAM", subtracted.getResultUnit());

        QuantityMeasurementEntity divided = service.calculate(
                new QuantityDTO(1.0, "YARDS"),
                new QuantityDTO(1.0, "FEET"),
                "DiViDe"
        );
        assertEquals(3.0, divided.getResult(), EPSILON);
        assertEquals("DIVIDE", divided.getOperation());
        assertEquals("RATIO", divided.getResultUnit());

        verify(repository, times(3)).save(any(QuantityMeasurementEntity.class));
    }

    @Test
    void testCalculateRejectsDivisionByZeroAndTemperatureArithmetic() {
        QuantityMeasurementException divByZero = assertThrows(
                QuantityMeasurementException.class,
                () -> service.calculate(
                        new QuantityDTO(10.0, "FEET"),
                        new QuantityDTO(0.0, "INCHES"),
                        "DIVIDE"
                )
        );
        assertTrue(divByZero.getMessage().contains("Calculation failed"));

        QuantityMeasurementException tempAdd = assertThrows(
                QuantityMeasurementException.class,
                () -> service.calculate(
                        new QuantityDTO(20.0, "CELSIUS"),
                        new QuantityDTO(10.0, "CELSIUS"),
                        "ADD"
                )
        );
        assertTrue(tempAdd.getMessage().contains("Temperature"));
        verify(repository, never()).save(any());
    }

    @Test
    void testValidationErrorsOnInputsAndOperations() {
        QuantityDTO blankUnit = new QuantityDTO();
        blankUnit.setValue(5.0);
        blankUnit.setUnit("   ");

        QuantityDTO nonFinite = new QuantityDTO(Double.NaN, "FEET");

        assertThrows(QuantityMeasurementException.class,
                () -> service.convert(blankUnit, "INCHES"));
        assertThrows(QuantityMeasurementException.class,
                () -> service.convert(nonFinite, "INCHES"));
        assertThrows(QuantityMeasurementException.class,
                () -> service.convert(new QuantityDTO(1.0, "FEET"), "KILOGRAM"));
        assertThrows(QuantityMeasurementException.class,
                () -> service.calculate(
                        new QuantityDTO(1.0, "FEET"),
                        new QuantityDTO(1.0, "FEET"),
                        "  "
                ));
        assertThrows(QuantityMeasurementException.class,
                () -> service.calculate(
                        new QuantityDTO(1.0, "FEET"),
                        new QuantityDTO(1.0, "FEET"),
                        null
                ));
    }

    @Test
    void testGetAllMeasurementsAndGetMeasurementById() {
        QuantityMeasurementEntity entity = new QuantityMeasurementEntity(1.0, "FEET");
        when(repository.findAll()).thenReturn(List.of(entity));
        when(repository.findById(entity.getId())).thenReturn(entity);

        List<QuantityMeasurementEntity> all = service.getAllMeasurements();
        assertEquals(1, all.size());
        assertSame(entity, all.get(0));

        assertSame(entity, service.getMeasurementById(entity.getId()));
        verify(repository).findAll();
        verify(repository).findById(entity.getId());

        assertThrows(QuantityMeasurementException.class,
                () -> service.getMeasurementById(null));
        assertThrows(QuantityMeasurementException.class,
                () -> service.getMeasurementById("   "));
    }
}
