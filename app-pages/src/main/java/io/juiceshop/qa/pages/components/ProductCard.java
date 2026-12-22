package io.juiceshop.qa.pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Component object for a single product tile, so tests never touch raw locators. */
public class ProductCard {

    private static final By NAME = By.cssSelector(".name");
    private static final By PRICE = By.cssSelector(".price");
    private static final By ADD_TO_BASKET = By.cssSelector("button[aria-label='Add to Basket']");

    private final WebElement root;

    public ProductCard(WebElement root) {
        this.root = root;
    }

    public String name() {
        return root.findElement(NAME).getText().trim();
    }

    public String price() {
        return root.findElement(PRICE).getText().trim();
    }

    public ProductCard addToBasket() {
        root.findElement(ADD_TO_BASKET).click();
        return this;
    }
}
