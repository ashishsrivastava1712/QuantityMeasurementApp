package com.quantitymeasurement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class LengthUnitTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testEnumConstantsAndNames() {
        assertEquals(4, LengthUnit.values().length);
        assertEquals("FEET", LengthUnit.FEET.getUnitName());
        assertEquals("INCHES", LengthUnit.INCHES.getUnitName());
        assertEquals("YARDS", LengthUnit.YARDS.getUnitName());
        assertEquals("CENTIMETERS", LengthUnit.CENTIMETERS.getUnitName());
    }

    @Test
    void testConversionFactors() {
        assertEquals(1.0, LengthUnit.FEET.getConversionFactor(), 1e-12);
        assertEquals(1.0 / 12.0, LengthUnit.INCHES.getConversionFactor(), 1e-12);
        assertEquals(3.0, LengthUnit.YARDS.getConversionFactor(), 1e-12);
        assertEquals(0.393701 / 12.0, LengthUnit.CENTIMETERS.getConversionFactor(), 1e-12);
    }

    @Test
    void testConvertToBaseUnitFeet() {
        assertEquals(5.0, LengthUnit.FEET.convertToBaseUnit(5.0), EPSILON);
        assertEquals(1.0, LengthUnit.INCHES.convertToBaseUnit(12.0), EPSILON);
        assertEquals(6.0, LengthUnit.YARDS.convertToBaseUnit(2.0), EPSILON);
        assertEquals(1.0, LengthUnit.CENTIMETERS.convertToBaseUnit(30.48), 1e-4);
    }

    @Test
    void testConvertFromBaseUnitFeet() {
        assertEquals(5.0, LengthUnit.FEET.convertFromBaseUnit(5.0), EPSILON);
        assertEquals(24.0, LengthUnit.INCHES.convertFromBaseUnit(2.0), EPSILON);
        assertEquals(2.0, LengthUnit.YARDS.convertFromBaseUnit(6.0), EPSILON);
        assertEquals(30.48, LengthUnit.CENTIMETERS.convertFromBaseUnit(1.0), 1e-3);
    }

    @ParameterizedTest
    @EnumSource(LengthUnit.class)
    void testZeroAndNegativeConversions(LengthUnit unit) {
        assertEquals(0.0, unit.convertToBaseUnit(0.0), EPSILON);
        assertEquals(0.0, unit.convertFromBaseUnit(0.0), EPSILON);

        double negativeBase = unit.convertToBaseUnit(-10.0);
        assertTrue(negativeBase < 0.0);
        assertEquals(-10.0, unit.convertFromBaseUnit(negativeBase), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(LengthUnit.class)
    void testRoundTripConversionPrecision(LengthUnit unit) {
        double original = 42.75;
        double base = unit.convertToBaseUnit(original);
        double restored = unit.convertFromBaseUnit(base);
        assertEquals(original, restored, 1e-9);
    }

    @ParameterizedTest
    @EnumSource(LengthUnit.class)
    void testArithmeticSupportEnabled(LengthUnit unit) {
        assertTrue(unit.supportsArithmetic());
        assertTrue(unit.supportsAddition());
        assertTrue(unit.supportsSubtraction());
        assertTrue(unit.supportsDivision());
        assertDoesNotThrow(() -> unit.validateOperationSupport("ADD"));
        assertDoesNotThrow(() -> unit.validateOperationSupport("SUBTRACT"));
        assertDoesNotThrow(() -> unit.validateOperationSupport("DIVIDE"));
    }
}
