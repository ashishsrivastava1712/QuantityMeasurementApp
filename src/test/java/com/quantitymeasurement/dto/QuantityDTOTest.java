package com.quantitymeasurement.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QuantityDTOTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDownValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @Test
    void testDefaultConstructorAndSetters() {
        QuantityDTO dto = new QuantityDTO();
        assertEquals(0.0, dto.getValue());
        assertNull(dto.getUnit());
        assertNull(dto.getMeasurementType());

        dto.setValue(12.5);
        dto.setUnit("FEET");
        assertEquals(12.5, dto.getValue());
        assertEquals("FEET", dto.getUnit());
        assertEquals("LengthUnit", dto.getMeasurementType());

        dto.setMeasurementType("CustomType");
        assertEquals("CustomType", dto.getMeasurementType());
    }

    @ParameterizedTest
    @CsvSource({
            "5.0, FEET, LengthUnit",
            "1000.0, GRAM, WeightUnit",
            "2.5, GALLON, VolumeUnit",
            "37.0, CELSIUS, TemperatureUnit",
            "273.15, KELVIN, TemperatureUnit"
    })
    void testTwoArgConstructorAutoResolvesMeasurementType(
            double value, String unit, String expectedType) {

        QuantityDTO dto = new QuantityDTO(value, unit);

        assertEquals(value, dto.getValue());
        assertEquals(unit, dto.getUnit());
        assertEquals(expectedType, dto.getMeasurementType());
    }

    @Test
    void testThreeArgConstructor() {
        QuantityDTO dto = new QuantityDTO(10.0, "WeightUnit", "KILOGRAM");

        assertEquals(10.0, dto.getValue());
        assertEquals("WeightUnit", dto.getMeasurementType());
        assertEquals("KILOGRAM", dto.getUnit());
    }

    @Test
    void testSetUnitHandlesBlankAndNullGracefully() {
        QuantityDTO dto = new QuantityDTO(1.0, "FEET");
        assertEquals("LengthUnit", dto.getMeasurementType());

        dto.setUnit("");
        assertEquals("", dto.getUnit());
        assertNull(dto.getMeasurementType());

        dto.setUnit("   ");
        assertNull(dto.getMeasurementType());

        dto.setUnit(null);
        assertNull(dto.getUnit());
        assertNull(dto.getMeasurementType());
    }

    @Test
    void testTwoArgConstructorAndSetUnitRejectUnknownUnit() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityDTO(1.0, "UNKNOWN"));

        QuantityDTO dto = new QuantityDTO();
        assertThrows(IllegalArgumentException.class,
                () -> dto.setUnit("LIGHTYEAR"));
    }

    @Test
    void testIsValueFiniteChecks() {
        QuantityDTO dto = new QuantityDTO(42.0, "FEET");
        assertTrue(dto.isValueFinite());

        dto.setValue(0.0);
        assertTrue(dto.isValueFinite());

        dto.setValue(-99.5);
        assertTrue(dto.isValueFinite());

        dto.setValue(Double.NaN);
        assertFalse(dto.isValueFinite());

        dto.setValue(Double.POSITIVE_INFINITY);
        assertFalse(dto.isValueFinite());

        dto.setValue(Double.NEGATIVE_INFINITY);
        assertFalse(dto.isValueFinite());
    }

    @Test
    void testJakartaValidationPassesForValidDTO() {
        QuantityDTO dto = new QuantityDTO(10.0, "FEET");
        Set<ConstraintViolation<QuantityDTO>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testJakartaValidationFailsForBlankUnit() {
        QuantityDTO dto = new QuantityDTO();
        dto.setValue(10.0);
        dto.setUnit("   ");

        Set<ConstraintViolation<QuantityDTO>> violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals("Measurement unit cannot be empty",
                violations.iterator().next().getMessage());
    }

    @Test
    void testJakartaValidationFailsForNonFiniteValue() {
        QuantityDTO dto = new QuantityDTO(Double.NaN, "FEET");

        Set<ConstraintViolation<QuantityDTO>> violations = validator.validate(dto);
        assertEquals(1, violations.size());
        assertEquals("Measurement value must be finite",
                violations.iterator().next().getMessage());
    }

    @Test
    void testToStringContainsAllFields() {
        QuantityDTO dto = new QuantityDTO(3.5, "LITRE");
        String text = dto.toString();

        assertTrue(text.contains("3.5"));
        assertTrue(text.contains("LITRE"));
        assertTrue(text.contains("VolumeUnit"));
    }
}
