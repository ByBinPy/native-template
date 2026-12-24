package org.example.services;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativeErrorTest {
    interface MissingFunction {
        @NativeName("missing_symbol")
        int missing();
    }

    interface InvalidParameter {
        int invalid(String text);
    }

    interface InvalidResult {
        boolean invalid();
    }

    private final Path path = Path.of(System.getProperty("example.library"));

    @Test
    void reportsMissingLibraryWithCause() {
        var error = assertThrows(NativeException.class,
                () -> Native.load(path.resolveSibling("missing_library"), MissingFunction.class));
        assertTrue(error.getMessage().contains("missing_library"));
        assertNotNull(error.getCause());
    }

    @Test
    void reportsMissingSymbolAtLoadTime() {
        var error = assertThrows(NativeException.class, () -> Native.load(path, MissingFunction.class));
        assertTrue(error.getMessage().contains("missing_symbol"));
        assertTrue(error.getMessage().contains(path.toString()));
    }

    @Test
    void rejectsUnsupportedParameterBeforeLookup() {
        var error = assertThrows(IllegalArgumentException.class, () -> Native.load(path, InvalidParameter.class));
        assertTrue(error.getMessage().contains("java.lang.String"));
    }

    @Test
    void rejectsUnsupportedResultBeforeLookup() {
        var error = assertThrows(IllegalArgumentException.class, () -> Native.load(path, InvalidResult.class));
        assertTrue(error.getMessage().contains("boolean"));
    }

    @Test
    void rejectsNonInterface() {
        assertThrows(IllegalArgumentException.class, () -> Native.load(path, Object.class));
    }
}
