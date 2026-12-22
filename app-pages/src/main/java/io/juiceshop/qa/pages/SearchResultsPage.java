package io.juiceshop.qa.pages;

import io.juiceshop.qa.core.wait.Waits;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchResultsPage extends BaseShopPage {

    private static final org.openqa.selenium.By NO_RESULTS =
            org.openqa.selenium.By.xpath("//*[contains(normalize-space(.), 'No results found')]");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    /** The grid settles into either product tiles or an explicit empty state. */
    @Step("Wait for the search results page")
    public SearchResultsPage waitForResults() {
        waitForUrl("/search");
        Waits.waitFor(driver, java.time.Duration.ofSeconds(15)).until(
                org.openqa.selenium.support.ui.ExpectedConditions.or(
                        org.openqa.selenium.support.ui.ExpectedConditions
                                .presenceOfElementLocated(PRODUCT_CARDS),
                        org.openqa.selenium.support.ui.ExpectedConditions
                                .presenceOfElementLocated(NO_RESULTS)));
        return this;
    }

    public int resultCount() {
        return elements(PRODUCT_CARDS).size();
    }

    public List<String> resultNames() {
        return elements(PRODUCT_NAMES).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
    }

    public boolean isEmpty() {
        return elements(PRODUCT_CARDS).isEmpty();
    }
}
