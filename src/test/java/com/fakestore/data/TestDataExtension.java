package com.fakestore.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.params.ParameterizedTest;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class TestDataExtension implements ParameterResolver {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(TestDataExtension.class);

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        if (isParameterizedTest(extensionContext)) {
            return false;
        }
        return findDirectoryAnnotation(extensionContext).isPresent();
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        TestDataDirectory directory = findDirectoryAnnotation(extensionContext)
                .orElseThrow(() -> new ParameterResolutionException("@TestDataDirectory не найдена на методе"));

        Method method = extensionContext.getRequiredTestMethod();
        JsonNode document = loadDocument(extensionContext, directory, method);
        Class<?> parameterType = parameterContext.getParameter().getType();
        String parameterName = parameterContext.getParameter().getName();

        try {
            if (method.getParameterCount() == 1) {
                return deserialize(document, parameterType, parameterContext.getParameter().getParameterizedType());
            }
            JsonNode fragment = document.get(parameterName);
            if (fragment == null || fragment.isMissingNode()) {
                throw new IllegalStateException(
                        "В %s нет поля '%s' для параметра метода %s"
                                .formatted(resolveResourcePath(directory, method), parameterName, method.getName()));
            }
            return deserialize(fragment, parameterType, parameterContext.getParameter().getParameterizedType());
        } catch (RuntimeException e) {
            throw new ParameterResolutionException(
                    "Ошибка загрузки тестовых данных для параметра " + parameterName, e);
        }
    }

    private static boolean isParameterizedTest(ExtensionContext extensionContext) {
        return extensionContext.getTestMethod()
                .map(method -> method.isAnnotationPresent(ParameterizedTest.class))
                .orElse(false);
    }

    private static java.util.Optional<TestDataDirectory> findDirectoryAnnotation(ExtensionContext extensionContext) {
        return extensionContext.getTestMethod().map(method -> method.getAnnotation(TestDataDirectory.class));
    }

    private JsonNode loadDocument(ExtensionContext context, TestDataDirectory directory, Method method) {
        String storeKey = resolveResourcePath(directory, method);
        return context.getStore(NAMESPACE)
                .getOrComputeIfAbsent(storeKey, key -> TestDataReader.readTree((String) key), JsonNode.class);
    }

    private static String resolveResourcePath(TestDataDirectory directory, Method method) {
        String base = directory.value().replace('\\', '/');
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String fileName = directory.file().isBlank() ? method.getName() : directory.file();
        return base + "/" + fileName + ".json";
    }

    private static Object deserialize(JsonNode node, Class<?> parameterType, Type genericType) {
        if (parameterType.equals(String.class)) {
            return node.isTextual() ? node.asText() : node.toString();
        }
        if (genericType instanceof ParameterizedType parameterizedType
                && parameterizedType.getRawType().equals(java.util.List.class)) {
            Type elementType = parameterizedType.getActualTypeArguments()[0];
            var javaType = TypeFactory.defaultInstance()
                    .constructCollectionType(java.util.List.class, (Class<?>) elementType);
            return MAPPER.convertValue(node, javaType);
        }
        return MAPPER.convertValue(node, parameterType);
    }
}