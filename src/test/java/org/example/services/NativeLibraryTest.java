package org.example.services;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeLibraryTest {
    interface Example {
        double calculate(int a, double b, float c);
        long identity64(long value);
        float half(float value);

        @NativeName("store_value")
        void storeValue(int value);

        @NativeName("read_value")
        int readValue();

        default float quarter(float value) {
            return half(half(value));
        }
    }

    private final Example library = Native.load(Path.of(System.getProperty("example.library")), Example.class);

    @Test
    void passesMixedArgumentsInOrder() {
        assertEquals(16.0, library.calculate(2, 3.5, 4.0f));
    }

    @Test
    void preservesAll64Bits() {
        assertEquals(5_000_000_000L, library.identity64(5_000_000_000L));
        assertEquals(Long.MIN_VALUE, library.identity64(Long.MIN_VALUE));
    }

    @Test
    void returnsFloat() {
        assertEquals(-1.25f, library.half(-2.5f));
    }

    @Test
    void callsRenamedVoidAndZeroArgumentFunctions() {
        for (int value : new int[]{42, -7, 0}) {
            library.storeValue(value);
            assertEquals(value, library.readValue());
        }
    }

    @Test
    void executesDefaultMethodInJava() {
        assertEquals(3.0f, library.quarter(12.0f));
    }

    @Test
    void handlesObjectMethodsLocally() {
        assertTrue(library.equals(library));
        assertNotEquals(library, new Object());
        assertEquals(System.identityHashCode(library), library.hashCode());
        assertTrue(library.toString().contains(Example.class.getName()));
    }
}
