package io.juiceshop.qa.pages;

import io.juiceshop.qa.core.wait.Waits;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;

public class LoginPage extends BaseShopPage {

    private static final By EMAIL = By.cssSelector("#email");
    private static final By PASSWORD = By.cssSelector("#password");
    private static final By LOGIN_BUTTON = By.cssSelector("#loginButton");
    private static final By NEW_CUSTOMER_LINK = By.cssSelector("#newCustomerLink");
    private static final By LOGIN_ERROR = By.cssSelector(".error, mat-error");
    private static final By CAPTCHA_CHALLENGE = By.cssSelector(
            "#captchaControl, input[name='captcha'], .captcha-container, iframe[src*='captcha']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the login page")
    public LoginPage open() {
        open("/#/login");
        dismissStartupOverlays();
        visible(LOGIN_BUTTON);
        return this;
    }

    @Step("Wait for the login page to load")
    public LoginPage awaitLoaded() {
        waitForUrl("/login");
        visible(LOGIN_BUTTON);
        return this;
    }

    public boolean isLoaded() {
        return currentUrl().contains("/login") && isVisible(LOGIN_BUTTON);
    }

    @Step("Log in as {email}")
    public HomePage login(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        Waits.waitFor(driver, Duration.ofSeconds(15))
                .until(webDriver -> webDriver.manage().getCookieNamed("token") != null);
        HomePage home = new HomePage(driver);
        home.waitForProducts();
        return home;
    }

    @Step("Log in with invalid credentials as {email}")
    public LoginPage loginExpectingFailure(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        Waits.waitFor(driver, Duration.ofSeconds(15))
                .until(org.openqa.selenium.support.ui.ExpectedConditions
                        .visibilityOfElementLocated(LOGIN_ERROR));
        return this;
    }

    public String errorMessage() {
        var errors = elements(LOGIN_ERROR);
        return errors.stream()
                .map(element -> element.getText().trim())
                .filter(message -> !message.isEmpty())
                .findFirst()
                .orElse("");
    }

    public RegisterPage openRegistration() {
        click(NEW_CUSTOMER_LINK);
        return new RegisterPage(driver);
    }

    public boolean hasErrorMessage() {
        return isVisible(LOGIN_ERROR);
    }

    public boolean canSubmit() {
        return isVisible(LOGIN_BUTTON) && visible(LOGIN_BUTTON).isEnabled();
    }

    public boolean hasCaptchaChallenge() {
        return elements(CAPTCHA_CHALLENGE).stream().anyMatch(WebElement::isDisplayed);
    }

    @Step("Attempt login (without waiting)")
    public LoginPage attemptLogin(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        return this;
    }
}
