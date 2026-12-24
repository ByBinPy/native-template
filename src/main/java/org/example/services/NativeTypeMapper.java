package org.example.services;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.reflect.Method;
import java.util.Arrays;

final class NativeTypeMapper {
    private NativeTypeMapper() {}

    static FunctionDescriptor createDescriptor(Method method) {
        MemoryLayout[] arguments = Arrays.stream(method.getParameterTypes())
                .map(type -> layout(type, method))
                .toArray(MemoryLayout[]::new);

        if (method.getReturnType() == void.class) {
            return FunctionDescriptor.ofVoid(arguments);
        }
        return FunctionDescriptor.of(layout(method.getReturnType(), method), arguments);
    }

    private static ValueLayout layout(Class<?> type, Method method) {
        if (type == int.class) return ValueLayout.JAVA_INT;
        if (type == long.class) return ValueLayout.JAVA_LONG;
        if (type == float.class) return ValueLayout.JAVA_FLOAT;
        if (type == double.class) return ValueLayout.JAVA_DOUBLE;
        throw new IllegalArgumentException("Unsupported native type " + type.getTypeName() + " in " + method);
    }
}
