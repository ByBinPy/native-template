package org.example.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

@EnabledOnOs(OS.WINDOWS)
class WindowsSystemLibraryTest {
    interface Kernel32 {
        @NativeName("GetCurrentProcessId")
        int currentProcessId();
    }

    interface RuntimeLibrary {
        int abs(int value);
        double sqrt(double value);
        double pow(double base, double exponent);
    }

    interface Example {
        float half(float value);
    }

    @Test
    void callsWindowsFunctionByNativeName() {
        var kernel = Native.load("kernel32.dll", Kernel32.class);
        assertEquals(ProcessHandle.current().pid(), Integer.toUnsignedLong(kernel.currentProcessId()));
    }

    @Test
    void interleavesCallsToRuntimeAndExampleDlls() {
        var runtime = Native.load("ucrtbase.dll", RuntimeLibrary.class);
        var example = Native.load(Path.of(System.getProperty("example.library")), Example.class);

        assertEquals(42, runtime.abs(-42));
        assertEquals(2.0f, example.half(4.0f));
        assertEquals(4.0, runtime.sqrt(16));
        assertEquals(-1.0f, example.half(-2.0f));
        assertEquals(1024.0, runtime.pow(2, 10));
    }
}
