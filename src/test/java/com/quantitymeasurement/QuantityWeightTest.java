package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityWeightTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testConstructorValidAndToString() {
        QuantityWeight weight = new QuantityWeight(2.5, WeightUnit.KILOGRAM);
        assertEquals(2.5, weight.getValue());
        assertEquals(WeightUnit.KILOGRAM, weight.getUnit());
        assertEquals("2.5 KILOGRAM", weight.toString());
    }

    @Test
    void testConstructorValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityWeight(Double.NaN, WeightUnit.KILOGRAM));
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityWeight(Double.POSITIVE_INFINITY, WeightUnit.GRAM));
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityWeight(Double.NEGATIVE_INFINITY, WeightUnit.POUND));
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityWeight(1.0, null));
    }

    @Test
    void testConvertToAcrossAllUnitsAndImmutability() {
        QuantityWeight oneKg = new QuantityWeight(1.0, WeightUnit.KILOGRAM);
        QuantityWeight inGrams = oneKg.convertTo(WeightUnit.GRAM);
        QuantityWeight inPounds = oneKg.convertTo(WeightUnit.POUND);

        assertEquals(1000.0, inGrams.getValue(), EPSILON);
        assertEquals(WeightUnit.GRAM, inGrams.getUnit());
        assertEquals(1.0 / 0.453592, inPounds.getValue(), EPSILON);
        assertEquals(WeightUnit.POUND, inPounds.getUnit());

        // Original remains unchanged
        assertEquals(1.0, oneKg.getValue());
        assertEquals(WeightUnit.KILOGRAM, oneKg.getUnit());

        // Round-trip
        QuantityWeight restored = inPounds.convertTo(WeightUnit.KILOGRAM);
        assertEquals(1.0, restored.getValue(), EPSILON);
    }

    @Test
    void testConvertToValidationAndOverflow() {
        QuantityWeight weight = new QuantityWeight(1.0, WeightUnit.KILOGRAM);
        assertThrows(NullPointerException.class, () -> weight.convertTo(null));

        QuantityWeight huge = new QuantityWeight(Double.MAX_VALUE, WeightUnit.KILOGRAM);
        assertThrows(ArithmeticException.class, () -> huge.convertTo(WeightUnit.GRAM));
    }

    @Test
    void testEqualsAndHashCodeContract() {
        QuantityWeight kg = new QuantityWeight(1.0, WeightUnit.KILOGRAM);
        QuantityWeight grams = new QuantityWeight(1000.0, WeightUnit.GRAM);
        QuantityWeight pound = new QuantityWeight(1.0, WeightUnit.POUND);
        QuantityWeight poundInGrams = new QuantityWeight(453.592, WeightUnit.GRAM);

        assertEquals(kg, kg);
        assertEquals(kg, grams);
        assertEquals(grams, kg);
        assertEquals(kg.hashCode(), grams.hashCode());
        assertEquals(pound, poundInGrams);
        assertEquals(pound.hashCode(), poundInGrams.hashCode());

        assertNotEquals(kg, pound);
        assertNotEquals(kg, null);
        assertNotEquals(kg, new QuantityLength(1.0, LengthUnit.FEET));
    }

    @Test
    void testAdditionOverloads() {
        QuantityWeight oneKg = new QuantityWeight(1.0, WeightUnit.KILOGRAM);
        QuantityWeight fiveHundredGrams = new QuantityWeight(500.0, WeightUnit.GRAM);

        QuantityWeight instanceDefault = oneKg.add(fiveHundredGrams);
        assertEquals(1.5, instanceDefault.getValue(), EPSILON);
        assertEquals(WeightUnit.KILOGRAM, instanceDefault.getUnit());

        QuantityWeight instanceTarget = oneKg.add(fiveHundredGrams, WeightUnit.GRAM);
        assertEquals(1500.0, instanceTarget.getValue(), EPSILON);
        assertEquals(WeightUnit.GRAM, instanceTarget.getUnit());

        QuantityWeight staticTwoArg = QuantityWeight.add(fiveHundredGrams, oneKg);
        assertEquals(1500.0, staticTwoArg.getValue(), EPSILON);
        assertEquals(WeightUnit.GRAM, staticTwoArg.getUnit());

        QuantityWeight staticThreeArg = QuantityWeight.add(oneKg, fiveHundredGrams, WeightUnit.POUND);
        assertEquals(1.5 / 0.453592, staticThreeArg.getValue(), EPSILON);
        assertEquals(WeightUnit.POUND, staticThreeArg.getUnit());
    }

    @Test
    void testAdditionValidationAndOverflow() {
        QuantityWeight valid = new QuantityWeight(1.0, WeightUnit.KILOGRAM);

        assertThrows(IllegalArgumentException.class, () -> valid.add(null));
        assertThrows(IllegalArgumentException.class, () -> QuantityWeight.add(null, valid));
        assertThrows(IllegalArgumentException.class, () -> QuantityWeight.add(null, valid, WeightUnit.KILOGRAM));
        assertThrows(IllegalArgumentException.class, () -> QuantityWeight.add(valid, null, WeightUnit.KILOGRAM));
        assertThrows(IllegalArgumentException.class, () -> QuantityWeight.add(valid, valid, null));

        QuantityWeight max = new QuantityWeight(Double.MAX_VALUE, WeightUnit.KILOGRAM);
        assertThrows(ArithmeticException.class, () -> max.add(max));

        QuantityWeight halfMax = new QuantityWeight(Double.MAX_VALUE / 2.0, WeightUnit.KILOGRAM);
        assertThrows(ArithmeticException.class,
                () -> QuantityWeight.add(halfMax, halfMax, WeightUnit.GRAM));
    }
}
