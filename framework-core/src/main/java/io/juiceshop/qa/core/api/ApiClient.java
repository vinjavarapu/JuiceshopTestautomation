package io.juiceshop.qa.core.api;

import io.juiceshop.qa.core.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Thin RestAssured wrapper so API checks share one specification with the UI tests. */
public class ApiClient {

    private final RequestSpecification specification;

    public ApiClient() {
        this(ConfigManager.apiBaseUri().toString());
    }

    public ApiClient(String baseUri) {
        this.specification = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    public Response get(String path) {
        return given(specification).when().get(path);
    }

    public Response get(String path, Map<String, ?> queryParameters) {
        return given(specification).queryParams(queryParameters).when().get(path);
    }

    public Response post(String path, Object body) {
        return given(specification).body(body).when().post(path);
    }

    public Response postRaw(String path, String json) {
        return given(specification).body(json).when().post(path);
    }
}
