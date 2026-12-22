package io.juiceshop.qa.core.data;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/** Reads test data from the classpath so suites stay data-driven. */
public final class JsonDataLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonDataLoader() {
    }

    public static <T> T read(String classpathResource, Class<T> type) {
        try (InputStream in = open(classpathResource)) {
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read test data " + classpathResource, e);
        }
    }

    public static <T> List<T> readList(String classpathResource, Class<T> type) {
        JavaType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, type);
        try (InputStream in = open(classpathResource)) {
            return MAPPER.readValue(in, listType);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read test data " + classpathResource, e);
        }
    }

    private static InputStream open(String classpathResource) {
        InputStream in = JsonDataLoader.class.getClassLoader().getResourceAsStream(classpathResource);
        if (in == null) {
            throw new IllegalArgumentException("Test data not found on classpath: " + classpathResource);
        }
        return in;
    }
}
