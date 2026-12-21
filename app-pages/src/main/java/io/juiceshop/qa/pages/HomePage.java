package io.juiceshop.qa.pages;

import io.juiceshop.qa.pages.components.ProductCard;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class HomePage extends BaseShopPage {

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the Juice Shop home page")
    public HomePage open() {
        open("/");
        dismissStartupOverlays();
        waitForProducts();
        return this;
    }

    @Step("Wait for the product grid to render")
    public HomePage waitForProducts() {
        visible(PRODUCT_CARDS);
        return this;
    }

    public boolean isLoaded() {
        return title().contains("OWASP Juice Shop") && productCount() > 0;
    }

    public int productCount() {
        return elements(PRODUCT_CARDS).size();
    }

    public List<ProductCard> products() {
        return elements(PRODUCT_CARDS).stream().map(ProductCard::new).toList();
    }

    public List<String> productNames() {
        return products().stream().map(ProductCard::name).toList();
    }

    @Step("Add the first product to the basket")
    public HomePage addFirstProductToBasket() {
        List<ProductCard> cards = products();
        if (cards.isEmpty()) {
            throw new IllegalStateException("No product tiles found on the home page");
        }
        cards.getFirst().addToBasket();
        return this;
    }

    @Step("Search for '{term}'")
    public SearchResultsPage search(String term) {
        clickIfPresent(SEARCH_OPEN, java.time.Duration.ofSeconds(5));
        type(SEARCH_INPUT, term);
        visible(SEARCH_INPUT).sendKeys(Keys.ENTER);
        return new SearchResultsPage(driver);
    }

    public boolean isLoggedIn() {
        return driver.manage().getCookieNamed("token") != null;
    }

    public String loggedInUser() {
        return accountMenuText();
    }

    public String liveRegionText() {
        return driver.findElements(By.cssSelector("[aria-live]")).stream()
                .filter(org.openqa.selenium.WebElement::isDisplayed)
                .map(org.openqa.selenium.WebElement::getText)
                .filter(text -> !text.isBlank())
                .findFirst()
                .orElse("");
    }

    public boolean accountControlsHidden() {
        return driver.findElements(ACCOUNT_MENU_BUTTON).stream()
                .noneMatch(org.openqa.selenium.WebElement::isDisplayed);
    }
}
