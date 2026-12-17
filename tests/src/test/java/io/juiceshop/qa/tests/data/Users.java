package io.juiceshop.qa.tests.data;

public record Users(Credentials admin, Credentials invalid) {

    public record Credentials(String email, String password) {
    }
}
