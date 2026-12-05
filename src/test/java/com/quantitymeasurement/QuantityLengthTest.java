package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityLengthTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testConstructorValidAndGetters() {
        QuantityLength length = new QuantityLength(2.5, LengthUnit.FEET);
        assertEquals(2.5, length.getValue());
        assertEquals(LengthUnit.FEET, length.getUnit());
        assertEquals("2.5 FEET", length.toString());
    }

    @Test
    void testConstructorValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityLength(Double.NaN, LengthUnit.FEET));
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityLength(Double.POSITIVE_INFINITY, LengthUnit.INCHES));
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityLength(Double.NEGATIVE_INFINITY, LengthUnit.YARDS));
        assertThrows(NullPointerException.class,
                () -> new QuantityLength(1.0, null));
    }

    @Test
    void testStaticConvertAcrossAllUnits() {
        assertEquals(12.0, QuantityLength.convert(1.0, LengthUnit.FEET, LengthUnit.INCHES), EPSILON);
        assertEquals(1.0, QuantityLength.convert(3.0, LengthUnit.FEET, LengthUnit.YARDS), EPSILON);
        assertEquals(36.0, QuantityLength.convert(1.0, LengthUnit.YARDS, LengthUnit.INCHES), EPSILON);
        assertEquals(1.0, QuantityLength.convert(2.54, LengthUnit.CENTIMETERS, LengthUnit.INCHES), EPSILON);
        assertEquals(0.0, QuantityLength.convert(0.0, LengthUnit.YARDS, LengthUnit.CENTIMETERS), EPSILON);
        assertEquals(-36.0, QuantityLength.convert(-1.0, LengthUnit.YARDS, LengthUnit.INCHES), EPSILON);
    }

    @Test
    void testStaticConvertValidationAndOverflow() {
        assertThrows(IllegalArgumentException.class,
                () -> QuantityLength.convert(Double.NaN, LengthUnit.FEET, LengthUnit.INCHES));
        assertThrows(IllegalArgumentException.class,
                () -> QuantityLength.convert(Double.POSITIVE_INFINITY, LengthUnit.FEET, LengthUnit.INCHES));
        assertThrows(NullPointerException.class,
                () -> QuantityLength.convert(1.0, null, LengthUnit.INCHES));
        assertThrows(NullPointerException.class,
                () -> QuantityLength.convert(1.0, LengthUnit.FEET, null));
        assertThrows(ArithmeticException.class,
                () -> QuantityLength.convert(Double.MAX_VALUE, LengthUnit.YARDS, LengthUnit.INCHES));
    }

    @Test
    void testInstanceConvertToIsImmutable() {
        QuantityLength original = new QuantityLength(2.0, LengthUnit.YARDS);
        QuantityLength converted = original.convertTo(LengthUnit.FEET);

        assertEquals(6.0, converted.getValue(), EPSILON);
        assertEquals(LengthUnit.FEET, converted.getUnit());
        assertEquals(2.0, original.getValue());
        assertEquals(LengthUnit.YARDS, original.getUnit());
    }

    @Test
    void testEqualsAndHashCodeContract() {
        QuantityLength yard = new QuantityLength(1.0, LengthUnit.YARDS);
        QuantityLength feet = new QuantityLength(3.0, LengthUnit.FEET);
        QuantityLength inches = new QuantityLength(36.0, LengthUnit.INCHES);
        QuantityLength different = new QuantityLength(2.0, LengthUnit.FEET);

        assertEquals(yard, yard);
        assertEquals(yard, feet);
        assertEquals(feet, yard);
        assertEquals(feet, inches);
        assertEquals(yard, inches);
        assertEquals(yard.hashCode(), feet.hashCode());
        assertEquals(feet.hashCode(), inches.hashCode());

        assertNotEquals(yard, different);
        assertNotEquals(yard, null);
        assertNotEquals(yard, "1.0 YARDS");
    }

    @Test
    void testAdditionOverloads() {
        QuantityLength oneFoot = new QuantityLength(1.0, LengthUnit.FEET);
        QuantityLength twelveInches = new QuantityLength(12.0, LengthUnit.INCHES);

        QuantityLength defaultTarget = oneFoot.add(twelveInches);
        assertEquals(2.0, defaultTarget.getValue(), EPSILON);
        assertEquals(LengthUnit.FEET, defaultTarget.getUnit());

        QuantityLength explicitTarget = oneFoot.add(twelveInches, LengthUnit.INCHES);
        assertEquals(24.0, explicitTarget.getValue(), EPSILON);
        assertEquals(LengthUnit.INCHES, explicitTarget.getUnit());

        QuantityLength staticObj = QuantityLength.add(oneFoot, twelveInches, LengthUnit.YARDS);
        assertEquals(2.0 / 3.0, staticObj.getValue(), EPSILON);
        assertEquals(LengthUnit.YARDS, staticObj.getUnit());

        QuantityLength staticRaw = QuantityLength.add(
                1.0, LengthUnit.YARDS, 3.0, LengthUnit.FEET, LengthUnit.FEET);
        assertEquals(6.0, staticRaw.getValue(), EPSILON);
        assertEquals(LengthUnit.FEET, staticRaw.getUnit());
    }

    @Test
    void testAdditionValidationAndOverflow() {
        QuantityLength valid = new QuantityLength(1.0, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class, () -> valid.add(null));
        assertThrows(IllegalArgumentException.class, () -> QuantityLength.add(null, valid, LengthUnit.FEET));
        assertThrows(IllegalArgumentException.class, () -> QuantityLength.add(valid, valid, null));

        QuantityLength max = new QuantityLength(Double.MAX_VALUE, LengthUnit.FEET);
        assertThrows(ArithmeticException.class, () -> max.add(max));

        QuantityLength halfMax = new QuantityLength(Double.MAX_VALUE / 2.0, LengthUnit.FEET);
        assertThrows(ArithmeticException.class,
                () -> QuantityLength.add(halfMax, halfMax, LengthUnit.INCHES));
    }
}
