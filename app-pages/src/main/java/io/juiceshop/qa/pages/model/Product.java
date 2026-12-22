package io.juiceshop.qa.pages.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Product(int id, String name, String description, double price, String image) {
}
