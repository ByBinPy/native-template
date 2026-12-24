package org.example;

import org.example.services.Native;
import org.example.services.NativeName;

import java.nio.file.Path;

public class Main {
    public interface ExampleLibrary {
        double calculate(int a, double b, float c);

        @NativeName("store_value")
        void storeValue(int value);

        @NativeName("read_value")
        int readValue();
    }

    static void main() {
        Path path = Path.of(System.getProperty("example.library"));
        ExampleLibrary library = Native.load(path, ExampleLibrary.class);
        System.out.println("Тестовая библиотека: " + path);
        System.out.println("calculate(2, 3.5, 4.0f) = " + library.calculate(2, 3.5, 4.0f));
        library.storeValue(42);
        System.out.println("readValue() = " + library.readValue());
    }
}
