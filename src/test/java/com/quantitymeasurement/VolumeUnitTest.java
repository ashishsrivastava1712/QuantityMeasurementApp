package com.quantitymeasurement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class VolumeUnitTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testEnumConstantsAndNames() {
        assertEquals(3, VolumeUnit.values().length);
        assertEquals("LITRE", VolumeUnit.LITRE.getUnitName());
        assertEquals("MILLILITRE", VolumeUnit.MILLILITRE.getUnitName());
        assertEquals("GALLON", VolumeUnit.GALLON.getUnitName());
    }

    @Test
    void testConversionFactors() {
        assertEquals(1.0, VolumeUnit.LITRE.getConversionFactor(), 1e-12);
        assertEquals(0.001, VolumeUnit.MILLILITRE.getConversionFactor(), 1e-12);
        assertEquals(3.78541, VolumeUnit.GALLON.getConversionFactor(), 1e-12);
    }

    @Test
    void testConvertToBaseUnitLitre() {
        assertEquals(4.0, VolumeUnit.LITRE.convertToBaseUnit(4.0), EPSILON);
        assertEquals(1.5, VolumeUnit.MILLILITRE.convertToBaseUnit(1500.0), EPSILON);
        assertEquals(7.57082, VolumeUnit.GALLON.convertToBaseUnit(2.0), EPSILON);
    }

    @Test
    void testConvertFromBaseUnitLitre() {
        assertEquals(4.0, VolumeUnit.LITRE.convertFromBaseUnit(4.0), EPSILON);
        assertEquals(1500.0, VolumeUnit.MILLILITRE.convertFromBaseUnit(1.5), EPSILON);
        assertEquals(1.0, VolumeUnit.GALLON.convertFromBaseUnit(3.78541), EPSILON);
    }

    @ParameterizedTest
    @EnumSource(VolumeUnit.class)
    void testZeroNegativeAndRoundTripConversions(VolumeUnit unit) {
        assertEquals(0.0, unit.convertToBaseUnit(0.0), EPSILON);
        assertEquals(0.0, unit.convertFromBaseUnit(0.0), EPSILON);

        double base = unit.convertToBaseUnit(18.25);
        assertEquals(18.25, unit.convertFromBaseUnit(base), 1e-9);

        double negBase = unit.convertToBaseUnit(-3.25);
        assertEquals(-3.25, unit.convertFromBaseUnit(negBase), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(VolumeUnit.class)
    void testArithmeticSupportEnabled(VolumeUnit unit) {
        assertTrue(unit.supportsArithmetic());
        assertTrue(unit.supportsAddition());
        assertTrue(unit.supportsSubtraction());
        assertTrue(unit.supportsDivision());
        assertDoesNotThrow(() -> unit.validateOperationSupport("DIVIDE"));
    }
}
