package io.juiceshop.qa.pages.api;

import io.juiceshop.qa.core.api.ApiClient;
import io.juiceshop.qa.pages.model.ProductSearchResponse;
import io.restassured.response.Response;

import java.util.Map;

/** Juice Shop REST endpoints used for hybrid UI/API checks and test-data seeding. */
public class JuiceShopApi extends ApiClient {

    public Response search(String term) {
        return get("/rest/products/search", Map.of("q", term));
    }

    public ProductSearchResponse searchProducts(String term) {
        return search(term).then()
                .statusCode(200)
                .extract()
                .as(ProductSearchResponse.class);
    }

    public Response loginRaw(String email, String password) {
        return post("/rest/user/login", Map.of("email", email, "password", password));
    }

    public String loginAndGetToken(String email, String password) {
        return loginRaw(email, password).then()
                .statusCode(200)
                .extract()
                .path("authentication.token");
    }

    public Response register(String email, String password, String passwordRepeat) {
        return post("/rest/user/register", Map.of(
                "email", email,
                "password", password,
                "passwordRepeat", passwordRepeat
        ));
    }

    public Response getCaptcha() {
        return get("/rest/captcha", Map.of());
    }

    public Response getUserProfile() {
        return get("/rest/user/profile", Map.of());
    }

    public Response submitFeedback(String comment, String rating) {
        return post("/rest/feedback", Map.of(
                "comment", comment,
                "rating", rating
        ));
    }

    public Response getBasketItems() {
        return get("/rest/basket", Map.of());
    }

    public Response logout() {
        return post("/rest/user/logout", Map.of());
    }
}
