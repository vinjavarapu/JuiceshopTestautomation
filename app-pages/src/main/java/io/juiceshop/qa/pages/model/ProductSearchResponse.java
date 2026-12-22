package io.juiceshop.qa.pages.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductSearchResponse(String status, List<Product> data) {
}
