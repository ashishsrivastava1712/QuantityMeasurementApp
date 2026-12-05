package com.quantitymeasurement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class TemperatureUnitTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testEnumConstantsAndNames() {
        assertEquals(3, TemperatureUnit.values().length);
        assertEquals("CELSIUS", TemperatureUnit.CELSIUS.getUnitName());
        assertEquals("FAHRENHEIT", TemperatureUnit.FAHRENHEIT.getUnitName());
        assertEquals("KELVIN", TemperatureUnit.KELVIN.getUnitName());
    }

    @Test
    void testConversionFactors() {
        assertEquals(1.0, TemperatureUnit.CELSIUS.getConversionFactor(), 1e-12);
        assertEquals(5.0 / 9.0, TemperatureUnit.FAHRENHEIT.getConversionFactor(), 1e-12);
        assertEquals(1.0, TemperatureUnit.KELVIN.getConversionFactor(), 1e-12);
    }

    @Test
    void testConvertToBaseUnitKelvin_KeyReferencePoints() {
        // Water freezing point: 0 C = 32 F = 273.15 K
        assertEquals(273.15, TemperatureUnit.CELSIUS.convertToBaseUnit(0.0), EPSILON);
        assertEquals(273.15, TemperatureUnit.FAHRENHEIT.convertToBaseUnit(32.0), EPSILON);
        assertEquals(273.15, TemperatureUnit.KELVIN.convertToBaseUnit(273.15), EPSILON);

        // Water boiling point: 100 C = 212 F = 373.15 K
        assertEquals(373.15, TemperatureUnit.CELSIUS.convertToBaseUnit(100.0), EPSILON);
        assertEquals(373.15, TemperatureUnit.FAHRENHEIT.convertToBaseUnit(212.0), EPSILON);
        assertEquals(373.15, TemperatureUnit.KELVIN.convertToBaseUnit(373.15), EPSILON);

        // Absolute zero: -273.15 C = -459.67 F = 0 K
        assertEquals(0.0, TemperatureUnit.CELSIUS.convertToBaseUnit(-273.15), EPSILON);
        assertEquals(0.0, TemperatureUnit.FAHRENHEIT.convertToBaseUnit(-459.67), 1e-4);
        assertEquals(0.0, TemperatureUnit.KELVIN.convertToBaseUnit(0.0), EPSILON);

        // Celsius / Fahrenheit crossover point: -40 C = -40 F = 233.15 K
        assertEquals(233.15, TemperatureUnit.CELSIUS.convertToBaseUnit(-40.0), EPSILON);
        assertEquals(233.15, TemperatureUnit.FAHRENHEIT.convertToBaseUnit(-40.0), EPSILON);
    }

    @Test
    void testConvertFromBaseUnitKelvin() {
        assertEquals(0.0, TemperatureUnit.CELSIUS.convertFromBaseUnit(273.15), EPSILON);
        assertEquals(32.0, TemperatureUnit.FAHRENHEIT.convertFromBaseUnit(273.15), EPSILON);
        assertEquals(273.15, TemperatureUnit.KELVIN.convertFromBaseUnit(273.15), EPSILON);

        assertEquals(37.0, TemperatureUnit.CELSIUS.convertFromBaseUnit(310.15), EPSILON);
        assertEquals(98.6, TemperatureUnit.FAHRENHEIT.convertFromBaseUnit(310.15), 1e-4);
    }

    @ParameterizedTest
    @EnumSource(TemperatureUnit.class)
    void testRoundTripConversionPrecision(TemperatureUnit unit) {
        for (double value : new double[]{-40.0, 0.0, 25.5, 100.0, 300.0}) {
            double kelvin = unit.convertToBaseUnit(value);
            double restored = unit.convertFromBaseUnit(kelvin);
            assertEquals(value, restored, EPSILON);
        }
    }

    @ParameterizedTest
    @EnumSource(TemperatureUnit.class)
    void testArithmeticOperationsAreNotSupported(TemperatureUnit unit) {
        assertFalse(unit.supportsArithmetic());
        assertFalse(unit.supportsAddition());
        assertFalse(unit.supportsSubtraction());
        assertFalse(unit.supportsDivision());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADD", "SUBTRACT", "DIVIDE"})
    void testValidateOperationSupportThrowsUnsupportedOperationException(String operation) {
        for (TemperatureUnit unit : TemperatureUnit.values()) {
            UnsupportedOperationException ex = assertThrows(
                    UnsupportedOperationException.class,
                    () -> unit.validateOperationSupport(operation)
            );
            assertTrue(ex.getMessage().contains(operation.toLowerCase()));
            assertTrue(ex.getMessage().contains("Temperature"));
        }
    }
}
