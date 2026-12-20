package io.juiceshop.qa.tests.data;

import io.juiceshop.qa.core.data.JsonDataLoader;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestData {

    private static final Users USERS = JsonDataLoader.read("testdata/users.json", Users.class);
    private static final AtomicInteger emailCounter = new AtomicInteger(0);

    private TestData() {
    }

    public static Users users() {
        return USERS;
    }

    // Unique email per test to avoid conflicts in parallel execution
    public static String uniqueEmail(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + emailCounter.incrementAndGet() + "@test.local";
    }

    // Boundary test values
    public static class BoundaryValues {
        public static final String MIN_LENGTH = "a";
        public static final String MAX_LENGTH = "a".repeat(255);
        public static final String MIN_NUMBER = "0";
        public static final String MAX_NUMBER = "2147483647";
        public static final String UNICODE_CHARS = "José 日本語 🚀✅";
        public static final String SPECIAL_CHARS = "& < > \" ' / \\";
        public static final String EMPTY = "";
        public static final String WHITESPACE = "   ";
    }

    // Injection payloads
    public static class Payloads {
        public static final String SQL_OR = "' OR '1'='1";
        public static final String SQL_DROP = "\"; DROP TABLE users;--";
        public static final String NOSQL_NE = "{\"$ne\": null}";
        public static final String XSS_SCRIPT = "<script>alert('XSS')</script>";
        public static final String XSS_IMG = "\" onload=\"alert(1)";
        public static final String PATH_TRAVERSAL = "../../etc/passwd";
        public static final String MALFORMED_URI = "%ZZ%invalid";
    }

    // Form validation test data
    public static class InvalidFormData {
        public static final String INVALID_EMAIL = "not-an-email";
        public static final String INVALID_PHONE = "abc-123";
        public static final String INVALID_DATE = "99/99/9999";
        public static final String NEGATIVE_NUMBER = "-50";
    }
}
