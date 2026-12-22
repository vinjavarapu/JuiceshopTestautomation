package io.juiceshop.qa.pages;

import io.juiceshop.qa.core.ui.BasePage;
import io.juiceshop.qa.core.wait.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Shared Juice Shop chrome: navigation bar, first-run dialogs, basket badge.
 * Juice Shop is an Angular SPA, so every page load dismisses the overlays that
 * would otherwise swallow clicks.
 */
public abstract class BaseShopPage extends BasePage {

    protected static final By WELCOME_BANNER_CLOSE = By.cssSelector("button[aria-label='Close Welcome Banner']");
    protected static final By COOKIE_BANNER_DISMISS = By.cssSelector("a[aria-label='dismiss cookie message']");
    protected static final By ACCOUNT_MENU_BUTTON = By.cssSelector("button#navbarAccount");
    protected static final By ACCOUNT_MENU_PANEL = By.cssSelector(".mat-mdc-menu-panel");
    protected static final By CART_BUTTON = By.cssSelector("button[aria-label='Show the shopping cart']");
    protected static final By CART_COUNTER = By.cssSelector("button[aria-label='Show the shopping cart'] .warn-notification");
    protected static final By SEARCH_OPEN = By.cssSelector("app-mat-search-bar button[aria-label='Open search']");
    protected static final By SEARCH_INPUT = By.cssSelector("app-mat-search-bar input");
    protected static final By OVERLAY_BACKDROP = By.cssSelector(".cdk-overlay-backdrop-showing");
    protected static final By PRODUCT_CARDS = By.cssSelector("app-product");
    protected static final By PRODUCT_NAMES = By.cssSelector("app-product .name");
    protected static final By ADD_TO_BASKET = By.cssSelector("app-product button[aria-label='Add to Basket']");

    protected BaseShopPage(WebDriver driver) {
        super(driver);
    }

    /**
     * The first-run dialog renders asynchronously and its backdrop swallows clicks,
     * so close it and then confirm the backdrop is really gone.
     */
    protected void dismissStartupOverlays() {
        clickIfPresent(WELCOME_BANNER_CLOSE, Duration.ofSeconds(8));
        clickIfPresent(COOKIE_BANNER_DISMISS, Duration.ofSeconds(5));
        try {
            Waits.waitFor(driver, Duration.ofSeconds(10))
                    .until(org.openqa.selenium.support.ui.ExpectedConditions
                            .invisibilityOfElementLocated(OVERLAY_BACKDROP));
        } catch (org.openqa.selenium.TimeoutException e) {
            log.debug("Overlay backdrop still present after dismissal");
        }
    }

    public int basketCount() {
        var counters = elements(CART_COUNTER);
        if (counters.isEmpty()) {
            return 0;
        }
        String raw = counters.getFirst().getText().trim();
        return raw.isEmpty() ? 0 : Integer.parseInt(raw);
    }

    public BasketPage openBasket() {
        click(CART_BUTTON);
        return new BasketPage(driver).awaitLoaded();
    }

    public LoginPage openLogin() {
        click(ACCOUNT_MENU_BUTTON);
        clickIfPresent(By.cssSelector("button[aria-label='Go to login page']"), Duration.ofSeconds(5));
        return new LoginPage(driver);
    }

    public String accountMenuText() {
        click(ACCOUNT_MENU_BUTTON);
        return text(ACCOUNT_MENU_PANEL);
    }

    public void logout() {
        click(ACCOUNT_MENU_BUTTON);
        visible(ACCOUNT_MENU_PANEL);
        click(By.xpath("//button[contains(@aria-label, 'Logout')]"));
        Waits.waitFor(driver, Duration.ofSeconds(5))
                .until(webDriver -> webDriver.manage().getCookieNamed("token") == null);
        driver.get("http://localhost:3000/#/login");
    }
}
