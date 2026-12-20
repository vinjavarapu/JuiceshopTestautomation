package io.juiceshop.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BaseShopPage {

    private static final By EMAIL = By.cssSelector("#emailControl");
    private static final By PASSWORD = By.cssSelector("#passwordControl");
    private static final By REPEAT_PASSWORD = By.cssSelector("#repeatPasswordControl");
    private static final By SECURITY_QUESTION = By.cssSelector("mat-select#securityQuestionControl");
    private static final By SECURITY_QUESTION_OPTION = By.cssSelector("mat-option");
    private static final By SECURITY_ANSWER = By.cssSelector("#securityAnswerControl");
    private static final By REGISTER_BUTTON = By.cssSelector("#registerButton");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the registration page")
    public RegisterPage open() {
        open("/#/register");
        dismissStartupOverlays();
        visible(REGISTER_BUTTON);
        return this;
    }

    @Step("Register a new account for {email}")
    public LoginPage register(String email, String password, String securityAnswer) {
        type(EMAIL, email);
        type(PASSWORD, password);
        type(REPEAT_PASSWORD, password);
        selectFirstSecurityQuestion();
        type(SECURITY_ANSWER, securityAnswer);
        click(REGISTER_BUTTON);
        return new LoginPage(driver);
    }

    @Step("Select the first security question")
    public RegisterPage selectFirstSecurityQuestion() {
        click(SECURITY_QUESTION);
        visible(SECURITY_QUESTION_OPTION).click();
        return this;
    }

    public boolean canSubmit() {
        return isVisible(REGISTER_BUTTON) && visible(REGISTER_BUTTON).isEnabled();
    }

    @Step("Fill registration form for {email}")
    public RegisterPage fill(String email, String password, String securityAnswer) {
        type(EMAIL, email);
        type(PASSWORD, password);
        type(REPEAT_PASSWORD, password);
        selectFirstSecurityQuestion();
        type(SECURITY_ANSWER, securityAnswer);
        return this;
    }
}
