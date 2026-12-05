package com.quantitymeasurement.model;

import com.quantitymeasurement.LengthUnit;
import com.quantitymeasurement.TemperatureUnit;
import com.quantitymeasurement.VolumeUnit;
import com.quantitymeasurement.WeightUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityModelTest {

    private static final double EPSILON = 1e-6;

    @Test
    void testLengthModelAccessorsAndBaseValue() {
        QuantityModel<LengthUnit> model = new QuantityModel<>(24.0, LengthUnit.INCHES);

        assertEquals(24.0, model.getValue());
        assertEquals(LengthUnit.INCHES, model.getUnit());
        assertEquals(2.0, model.getBaseValue(), EPSILON);
        assertEquals("LengthUnit", model.getMeasurementType());
        assertTrue(model.toString().contains("24.0"));
        assertTrue(model.toString().contains("INCHES"));
    }

    @Test
    void testWeightModelAccessorsAndBaseValue() {
        QuantityModel<WeightUnit> model = new QuantityModel<>(2500.0, WeightUnit.GRAM);

        assertEquals(2500.0, model.getValue());
        assertEquals(WeightUnit.GRAM, model.getUnit());
        assertEquals(2.5, model.getBaseValue(), EPSILON);
        assertEquals("WeightUnit", model.getMeasurementType());
    }

    @Test
    void testVolumeModelAccessorsAndBaseValue() {
        QuantityModel<VolumeUnit> model = new QuantityModel<>(1.0, VolumeUnit.GALLON);

        assertEquals(1.0, model.getValue());
        assertEquals(VolumeUnit.GALLON, model.getUnit());
        assertEquals(3.78541, model.getBaseValue(), EPSILON);
        assertEquals("VolumeUnit", model.getMeasurementType());
    }

    @Test
    void testTemperatureModelNonLinearBaseValue() {
        QuantityModel<TemperatureUnit> celsius =
                new QuantityModel<>(100.0, TemperatureUnit.CELSIUS);
        QuantityModel<TemperatureUnit> fahrenheit =
                new QuantityModel<>(212.0, TemperatureUnit.FAHRENHEIT);

        assertEquals(373.15, celsius.getBaseValue(), EPSILON);
        assertEquals(373.15, fahrenheit.getBaseValue(), EPSILON);
        assertEquals("TemperatureUnit", celsius.getMeasurementType());
    }

    @Test
    void testConstructorRejectsNullUnit() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new QuantityModel<>(10.0, null)
        );
        assertEquals("Measurement unit cannot be null", ex.getMessage());
    }
}
