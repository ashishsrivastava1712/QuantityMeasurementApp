package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class SupportsArithmeticTest {

    @Test
    void testFunctionalInterfaceAnnotationPresent() {
        assertTrue(SupportsArithmetic.class.isInterface());
        assertTrue(SupportsArithmetic.class.isAnnotationPresent(FunctionalInterface.class));
        assertEquals(1, SupportsArithmetic.class.getDeclaredMethods().length);
    }

    @Test
    void testLambdaReturningTrue() {
        SupportsArithmetic supported = () -> true;
        assertTrue(supported.isSupported());
    }

    @Test
    void testLambdaReturningFalse() {
        SupportsArithmetic unsupported = () -> false;
        assertFalse(unsupported.isSupported());
    }

    @Test
    void testMethodReferenceBinding() {
        AtomicBoolean flag = new AtomicBoolean(true);
        SupportsArithmetic dynamicCapability = flag::get;

        assertTrue(dynamicCapability.isSupported());
        flag.set(false);
        assertFalse(dynamicCapability.isSupported());
    }

    @Test
    void testDefaultArithmeticSupportInIMeasurable() {
        SupportsArithmetic defaultSupport = IMeasurable.DEFAULT_ARITHMETIC_SUPPORT;
        assertNotNull(defaultSupport);
        assertTrue(defaultSupport.isSupported());
    }
}
