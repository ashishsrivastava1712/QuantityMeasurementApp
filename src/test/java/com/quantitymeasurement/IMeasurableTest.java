package com.quantitymeasurement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class IMeasurableTest {

    private static final class CustomLinearUnit implements IMeasurable {
        @Override
        public double getConversionFactor() {
            return 2.0;
        }

        @Override
        public double convertToBaseUnit(double value) {
            return value * 2.0;
        }

        @Override
        public double convertFromBaseUnit(double baseValue) {
            return baseValue / 2.0;
        }

        @Override
        public String getUnitName() {
            return "CUSTOM";
        }
    }

    @Test
    void testDefaultArithmeticSupportConstant() {
        assertNotNull(IMeasurable.DEFAULT_ARITHMETIC_SUPPORT);
        assertTrue(IMeasurable.DEFAULT_ARITHMETIC_SUPPORT.isSupported());
    }

    @Test
    void testDefaultMethodsOnCustomImplementation() {
        IMeasurable unit = new CustomLinearUnit();

        assertTrue(unit.supportsArithmetic());
        assertTrue(unit.supportsAddition());
        assertTrue(unit.supportsSubtraction());
        assertTrue(unit.supportsDivision());
        assertDoesNotThrow(() -> unit.validateOperationSupport("ADD"));
        assertDoesNotThrow(() -> unit.validateOperationSupport("SUBTRACT"));
        assertDoesNotThrow(() -> unit.validateOperationSupport("DIVIDE"));
    }

    @ParameterizedTest
    @CsvSource({
            "FEET, LengthUnit",
            "INCHES, LengthUnit",
            "YARDS, LengthUnit",
            "CENTIMETERS, LengthUnit",
            "KILOGRAM, WeightUnit",
            "GRAM, WeightUnit",
            "POUND, WeightUnit",
            "LITRE, VolumeUnit",
            "MILLILITRE, VolumeUnit",
            "GALLON, VolumeUnit",
            "CELSIUS, TemperatureUnit",
            "FAHRENHEIT, TemperatureUnit",
            "KELVIN, TemperatureUnit"
    })
    void testGetUnitAndMeasurementTypeForAllSupportedUnits(String unitName, String expectedType) {
        IMeasurable resolved = IMeasurable.getUnit(unitName);

        assertNotNull(resolved);
        assertEquals(unitName, resolved.getUnitName());
        assertEquals(expectedType, IMeasurable.getMeasurementType(unitName));
    }

    @Test
    void testGetUnitTrimsAndIgnoresCase() {
        assertEquals(LengthUnit.FEET, IMeasurable.getUnit("  feet  "));
        assertEquals(WeightUnit.KILOGRAM, IMeasurable.getUnit("Kilogram"));
        assertEquals(VolumeUnit.LITRE, IMeasurable.getUnit("litre "));
        assertEquals(TemperatureUnit.CELSIUS, IMeasurable.getUnit(" cElSiUs"));
        assertEquals("TemperatureUnit", IMeasurable.getMeasurementType(" kelvin "));
    }

    @Test
    void testGetUnitRejectsNull() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> IMeasurable.getUnit(null)
        );
        assertTrue(ex.getMessage().contains("null or empty"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    void testGetUnitRejectsBlankStrings(String blank) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> IMeasurable.getUnit(blank)
        );
        assertTrue(ex.getMessage().contains("null or empty"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"METERS", "OUNCE", "RANKINE", "INVALID"})
    void testGetUnitRejectsUnsupportedUnit(String invalidUnit) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> IMeasurable.getUnit(invalidUnit)
        );
        assertTrue(ex.getMessage().contains("Unsupported measurement unit"));
    }

    @Test
    void testGetMeasurementTypeRejectsInvalidUnit() {
        assertThrows(IllegalArgumentException.class,
                () -> IMeasurable.getMeasurementType("UNKNOWN"));
        assertThrows(IllegalArgumentException.class,
                () -> IMeasurable.getMeasurementType(null));
    }

    @Test
    void testPolymorphicArithmeticSupportAcrossCategories() {
        assertTrue(LengthUnit.FEET.supportsAddition());
        assertTrue(WeightUnit.GRAM.supportsSubtraction());
        assertTrue(VolumeUnit.GALLON.supportsDivision());

        assertFalse(TemperatureUnit.CELSIUS.supportsArithmetic());
        assertFalse(TemperatureUnit.CELSIUS.supportsAddition());
        assertFalse(TemperatureUnit.FAHRENHEIT.supportsSubtraction());
        assertFalse(TemperatureUnit.KELVIN.supportsDivision());
        assertThrows(UnsupportedOperationException.class,
                () -> TemperatureUnit.CELSIUS.validateOperationSupport("ADD"));
    }
}
