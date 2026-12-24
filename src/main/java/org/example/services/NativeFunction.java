package org.example.services;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

record NativeFunction(MethodHandle handle) {
    static NativeFunction bind(SymbolLookup library, String libraryName, Method method) {
        FunctionDescriptor descriptor = NativeTypeMapper.createDescriptor(method);
        NativeName annotation = method.getAnnotation(NativeName.class);
        String symbol = annotation == null ? method.getName() : annotation.value();

        MemorySegment address = library.find(symbol).orElseThrow(() ->
                new NativeException("Function '" + symbol + "' not found in " + libraryName + " for " + method));
        return new NativeFunction(Linker.nativeLinker().downcallHandle(address, descriptor));
    }

    Object invoke(Object[] args) throws Throwable {
        return args == null ? handle.invokeWithArguments() : handle.invokeWithArguments(args);
    }
}
