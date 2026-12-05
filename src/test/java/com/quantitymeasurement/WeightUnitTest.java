package com.quantitymeasurement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class WeightUnitTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testEnumConstantsAndNames() {
        assertEquals(3, WeightUnit.values().length);
        assertEquals("KILOGRAM", WeightUnit.KILOGRAM.getUnitName());
        assertEquals("GRAM", WeightUnit.GRAM.getUnitName());
        assertEquals("POUND", WeightUnit.POUND.getUnitName());
    }

    @Test
    void testConversionFactors() {
        assertEquals(1.0, WeightUnit.KILOGRAM.getConversionFactor(), 1e-12);
        assertEquals(0.001, WeightUnit.GRAM.getConversionFactor(), 1e-12);
        assertEquals(0.453592, WeightUnit.POUND.getConversionFactor(), 1e-12);
    }

    @Test
    void testConvertToBaseUnitKilogram() {
        assertEquals(3.5, WeightUnit.KILOGRAM.convertToBaseUnit(3.5), EPSILON);
        assertEquals(2.5, WeightUnit.GRAM.convertToBaseUnit(2500.0), EPSILON);
        assertEquals(0.907184, WeightUnit.POUND.convertToBaseUnit(2.0), EPSILON);
    }

    @Test
    void testConvertFromBaseUnitKilogram() {
        assertEquals(3.5, WeightUnit.KILOGRAM.convertFromBaseUnit(3.5), EPSILON);
        assertEquals(2500.0, WeightUnit.GRAM.convertFromBaseUnit(2.5), EPSILON);
        assertEquals(1.0, WeightUnit.POUND.convertFromBaseUnit(0.453592), EPSILON);
    }

    @ParameterizedTest
    @EnumSource(WeightUnit.class)
    void testZeroNegativeAndRoundTripConversions(WeightUnit unit) {
        assertEquals(0.0, unit.convertToBaseUnit(0.0), EPSILON);
        assertEquals(0.0, unit.convertFromBaseUnit(0.0), EPSILON);

        double base = unit.convertToBaseUnit(123.456);
        assertEquals(123.456, unit.convertFromBaseUnit(base), 1e-9);

        double negativeBase = unit.convertToBaseUnit(-7.5);
        assertEquals(-7.5, unit.convertFromBaseUnit(negativeBase), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(WeightUnit.class)
    void testArithmeticSupportEnabled(WeightUnit unit) {
        assertTrue(unit.supportsArithmetic());
        assertTrue(unit.supportsAddition());
        assertTrue(unit.supportsSubtraction());
        assertTrue(unit.supportsDivision());
        assertDoesNotThrow(() -> unit.validateOperationSupport("ADD"));
    }
}
