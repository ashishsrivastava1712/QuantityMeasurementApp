package com.quantitymeasurement.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityMeasurementExceptionTest {

    @Test
    void testMessageOnlyConstructor() {
        QuantityMeasurementException ex =
                new QuantityMeasurementException("Unsupported operation: MULTIPLY");

        assertEquals("Unsupported operation: MULTIPLY", ex.getMessage());
        assertNull(ex.getCause());
        assertInstanceOf(RuntimeException.class, ex);
    }

    @Test
    void testMessageAndCauseConstructor() {
        ArithmeticException rootCause =
                new ArithmeticException("Division by zero is not allowed");
        QuantityMeasurementException ex =
                new QuantityMeasurementException("Calculation failed", rootCause);

        assertEquals("Calculation failed", ex.getMessage());
        assertSame(rootCause, ex.getCause());
    }

    @Test
    void testThrowAndCatchAsRuntimeException() {
        RuntimeException caught = assertThrows(RuntimeException.class, () -> {
            throw new QuantityMeasurementException("Invalid unit");
        });

        assertInstanceOf(QuantityMeasurementException.class, caught);
        assertEquals("Invalid unit", caught.getMessage());
    }
}
