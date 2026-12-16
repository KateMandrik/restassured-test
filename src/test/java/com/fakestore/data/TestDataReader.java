package com.fakestore.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class TestDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestDataReader() {
    }

    public static JsonNode readTree(String classpathResource) {
        try (InputStream stream = openStream(classpathResource)) {
            return MAPPER.readTree(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать JSON: " + classpathResource, e);
        }
    }

    public static <T> T read(String classpathResource, Class<T> type) {
        try (InputStream stream = openStream(classpathResource)) {
            return MAPPER.readValue(stream, type);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать тестовые данные: " + classpathResource, e);
        }
    }

    public static <T> T read(String classpathResource, JavaType type) {
        try (InputStream stream = openStream(classpathResource)) {
            return MAPPER.readValue(stream, type);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать тестовые данные: " + classpathResource, e);
        }
    }

    public static <T> List<T> readList(String classpathResource, Class<T> elementType) {
        JavaType listType = TypeFactory.defaultInstance().constructCollectionType(List.class, elementType);
        return read(classpathResource, listType);
    }

    public static String write(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось сериализовать тестовые данные", e);
        }
    }

    public static String readRaw(String classpathResource) {
        try (InputStream stream = openStream(classpathResource)) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать тестовые данные: " + classpathResource, e);
        }
    }

    private static InputStream openStream(String classpathResource) {
        String normalized = classpathResource.startsWith("/")
                ? classpathResource.substring(1)
                : classpathResource;
        InputStream stream = TestDataReader.class.getClassLoader().getResourceAsStream(normalized);
        if (stream == null) {
            throw new IllegalStateException("Файл тестовых данных не найден в classpath: " + normalized);
        }
        return stream;
    }
}