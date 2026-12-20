package io.juiceshop.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Error page (404, 403, 500). */
public class ErrorPage extends BaseShopPage {

    private static final By ERROR_HEADING = By.cssSelector("[class*='error'] h1, [class*='error-title']");
    private static final By HOME_LINK = By.cssSelector("a[href='/#/'], button:contains('Home')");

    public ErrorPage(WebDriver driver) {
        super(driver);
    }

    public boolean is404() {
        return currentUrl().contains("404") || isVisible(ERROR_HEADING);
    }

    public boolean isForbidden() {
        return currentUrl().contains("403") || text(ERROR_HEADING).contains("403");
    }

    public String getErrorMessage() {
        return text(ERROR_HEADING);
    }

    public HomePage goHome() {
        click(HOME_LINK);
        return new HomePage(driver).open();
    }
}
