package org.example.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MacOsSystemLibraryTest {
    interface StandardLibrary {
        @NativeName("abs")
        int absoluteValue(int value);

        int getpid();
    }

    interface MathLibrary {
        double sqrt(double value);
        double pow(double base, double exponent);
    }

    interface Example {
        float half(float value);
    }

    @Test
    @EnabledOnOs(OS.MAC)
    void callsMacOsSystemLibrary() {
        String system = "/usr/lib/libSystem.B.dylib";
        var libc = Native.load(system, StandardLibrary.class);
        var math = Native.load(system, MathLibrary.class);
        var example = Native.load(Path.of(System.getProperty("example.library")), Example.class);

        assertEquals(42, libc.absoluteValue(-42));
        assertEquals(4.0, math.sqrt(16));
        assertEquals(2.0f, example.half(4.0f));
        assertEquals(ProcessHandle.current().pid(), libc.getpid());
        assertEquals(1024.0, math.pow(2, 10));
        assertEquals(-1.0f, example.half(-2.0f));
    }
}
