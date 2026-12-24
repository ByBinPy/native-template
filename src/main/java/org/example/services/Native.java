package org.example.services;

import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.function.Supplier;

public final class Native {
    private Native() {}

    public static <T> T load(String name, Class<T> type) {
        return load(name, type, () -> SymbolLookup.libraryLookup(name, Arena.ofAuto()));
    }

    public static <T> T load(Path path, Class<T> type) {
        return load(path.toString(), type, () -> SymbolLookup.libraryLookup(path, Arena.ofAuto()));
    }

    private static <T> T load(String name, Class<T> type, Supplier<SymbolLookup> loader) {
        if (!type.isInterface()) {
            throw new IllegalArgumentException("Expected an interface, got " + type.getName());
        }

        SymbolLookup library;
        try {
            library = loader.get();
        } catch (IllegalArgumentException | UnsatisfiedLinkError e) {
            throw new NativeException("Cannot load native library: " + name, e);
        }

        var handler = new NativeInvocationHandler(type, name, library);
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
