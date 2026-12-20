package io.juiceshop.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class BasketPage extends BaseShopPage {

    private static final By TABLE = By.cssSelector("app-basket mat-table, app-purchase-basket mat-table");
    // Get rows excluding headers: mat-row is data row, mat-header-row is header
    private static final By ROWS = By.cssSelector("app-basket mat-row:not(.mat-mdc-header-row), app-basket cdk-row");
    private static final By PRODUCT_CELLS = By.cssSelector(
            "app-basket mat-cell.cdk-column-product, app-basket .mat-mdc-cell.cdk-column-product");

    public BasketPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the basket page")
    public BasketPage open() {
        open("/#/basket");
        dismissStartupOverlays();
        return awaitLoaded();
    }

    /** The route changes before the table renders, so counting rows needs this wait. */
    @Step("Wait for the basket table to render")
    public BasketPage awaitLoaded() {
        waitForUrl("/basket");
        visible(TABLE);
        // Wait for at least one row to be present (or confirm table is truly empty)
        try {
            java.time.Duration timeout = java.time.Duration.ofSeconds(5);
            io.juiceshop.qa.core.wait.Waits.waitFor(driver, timeout)
                    .until(d -> !elements(ROWS).isEmpty());
        } catch (org.openqa.selenium.TimeoutException e) {
            // Table might be empty, which is valid - just log it
        }
        return this;
    }

    public boolean isLoaded() {
        return currentUrl().contains("/basket") && isVisible(TABLE);
    }

    public int itemCount() {
        return elements(ROWS).size();
    }

    public List<String> itemNames() {
        return elements(PRODUCT_CELLS).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
    }
}
