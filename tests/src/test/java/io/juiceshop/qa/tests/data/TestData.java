package io.juiceshop.qa.tests.data;

import io.juiceshop.qa.core.data.JsonDataLoader;

public final class TestData {

    private static final Users USERS = JsonDataLoader.read("testdata/users.json", Users.class);

    private TestData() {
    }

    public static Users users() {
        return USERS;
    }
}
