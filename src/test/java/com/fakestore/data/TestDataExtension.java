package com.fakestore.data;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class TestDataExtension implements ParameterResolver {

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.isAnnotated(TestData.class);
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        TestData annotation = parameterContext.findAnnotation(TestData.class)
                .orElseThrow(() -> new ParameterResolutionException("@TestData не найдена"));
        String resource = annotation.value();
        Class<?> parameterType = parameterContext.getParameter().getType();

        try {
            if (parameterType.equals(String.class)) {
                return TestDataReader.readRaw(resource);
            }
            Type genericType = parameterContext.getParameter().getParameterizedType();
            if (genericType instanceof ParameterizedType parameterizedType
                    && parameterizedType.getRawType().equals(java.util.List.class)) {
                Type elementType = parameterizedType.getActualTypeArguments()[0];
                var javaType = com.fasterxml.jackson.databind.type.TypeFactory.defaultInstance()
                        .constructParametricType(java.util.List.class, (Class<?>) elementType);
                return TestDataReader.read(resource, javaType);
            }
            return TestDataReader.read(resource, parameterType);
        } catch (RuntimeException e) {
            throw new ParameterResolutionException(
                    "Ошибка загрузки @TestData(" + resource + ") в параметр "
                            + parameterContext.getParameter().getName(), e);
        }
    }
}