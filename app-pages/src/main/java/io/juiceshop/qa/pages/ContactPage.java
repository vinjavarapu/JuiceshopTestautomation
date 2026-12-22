package io.juiceshop.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.JavascriptExecutor;
import io.juiceshop.qa.pages.api.JuiceShopApi;

/** Contact/feedback form page. */
public class ContactPage extends BaseShopPage {

    private static final By COMMENT_FIELD = By.cssSelector("textarea");
    private static final By RATING_FIELD = By.cssSelector("#rating");
    private static final By CAPTCHA_FIELD = By.cssSelector("#captchaControl");
    private static final By SUBMIT_BUTTON = By.cssSelector("#submitButton");
    private static final By SUCCESS_MESSAGE = By.cssSelector("[class*='success'], mat-snack-bar");
    private static final By ERROR_MESSAGE = By.cssSelector("[class*='error']");

    public ContactPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open contact page")
    public ContactPage open() {
        open("/#/contact");
        dismissStartupOverlays();
        return this;
    }

    public boolean isLoaded() {
        return currentUrl().contains("/contact") && isVisible(COMMENT_FIELD);
    }

    @Step("Submit feedback: '{comment}'")
    public ContactPage submitFeedback(String comment) {
        type(COMMENT_FIELD, comment);
        if (comment.isBlank()) {
            return this;
        }
        if (isVisible(RATING_FIELD)) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value=3; arguments[0].dispatchEvent(new Event('input',{bubbles:true}));"
                            + "arguments[0].dispatchEvent(new Event('change',{bubbles:true}));",
                    driver.findElement(RATING_FIELD));
        }
        try {
            var captcha = new JuiceShopApi().getCaptcha();
            String answer = String.valueOf(captcha.jsonPath().getInt("answer"));
            if (isVisible(CAPTCHA_FIELD)) {
                type(CAPTCHA_FIELD, answer);
            }
        } catch (RuntimeException ignored) {
            log.debug("Unable to obtain feedback CAPTCHA");
        }
        click(SUBMIT_BUTTON);
        return this;
    }

    public boolean canSubmit() {
        return isVisible(SUBMIT_BUTTON) && visible(SUBMIT_BUTTON).isEnabled();
    }

    @Step("Enter feedback draft")
    public ContactPage enterDraft(String comment) {
        type(COMMENT_FIELD, comment);
        return this;
    }

    public String draftText() {
        return visible(COMMENT_FIELD).getAttribute("value");
    }

    public boolean isDraftStored(String comment) {
        Object stored = ((JavascriptExecutor) driver).executeScript(
                "return Object.keys(sessionStorage).concat(Object.keys(localStorage))"
                        + ".some(key => (sessionStorage.getItem(key) || localStorage.getItem(key) || '')"
                        + ".includes(arguments[0]))", comment);
        return Boolean.TRUE.equals(stored);
    }

    public boolean hasUnsavedChangesWarning() {
        return elements(By.cssSelector("[role='alert'], mat-dialog-container, .mat-mdc-dialog-container"))
                .stream().anyMatch(element -> element.isDisplayed()
                        && element.getText().toLowerCase().contains("unsaved"));
    }

    public boolean hasSuccessMessage() {
        return isVisible(SUCCESS_MESSAGE);
    }

    public boolean hasErrorMessage() {
        return isVisible(ERROR_MESSAGE);
    }

    public String getSuccessMessage() {
        return text(SUCCESS_MESSAGE);
    }
}
