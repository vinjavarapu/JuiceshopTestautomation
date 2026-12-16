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
}
