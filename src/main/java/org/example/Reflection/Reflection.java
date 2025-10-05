package org.example.Reflection;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

public class Reflection {
    public static String[] getPropertyNames(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .map(Field::getName)
                .toArray(String[]::new);
    }

    public static Object[] getPropertyValues(Object obj) throws IllegalAccessException {
        List<Field> fields = Arrays.asList(obj.getClass().getDeclaredFields());
        return fields.stream()
                .peek(f -> f.setAccessible(true))
                .map(f -> {
                    try {
                        return f.get(obj);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toArray();
    }
}
