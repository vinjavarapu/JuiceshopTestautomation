package io.juiceshop.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Contact/feedback form page. */
public class ContactPage extends BaseShopPage {

    private static final By COMMENT_FIELD = By.cssSelector("textarea");
    private static final By SUBMIT_BUTTON = By.cssSelector("button[type='submit']");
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
        click(SUBMIT_BUTTON);
        return this;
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
