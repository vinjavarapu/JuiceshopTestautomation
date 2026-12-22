package io.juiceshop.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.nio.file.Path;

/** Complaint form with an optional file attachment. */
public class ComplaintPage extends BaseShopPage {

    private static final By FILE_INPUT = By.cssSelector("input[type='file']");
    private static final By VALIDATION_ERROR =
            By.cssSelector("mat-error, [role='alert'], .error, .mat-mdc-form-field-error");

    public ComplaintPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open complaint form")
    public ComplaintPage open() {
        open("/#/complain");
        dismissStartupOverlays();
        visible(FILE_INPUT);
        return this;
    }

    @Step("Choose attachment {file}")
    public ComplaintPage chooseAttachment(Path file) {
        visible(FILE_INPUT).sendKeys(file.toAbsolutePath().toString());
        return this;
    }

    public String acceptedFileTypes() {
        return attribute(FILE_INPUT, "accept");
    }

    public boolean hasSelectedFile() {
        Number count = (Number) ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return arguments[0].files.length", visible(FILE_INPUT));
        return count.intValue() > 0;
    }

    public boolean hasValidationError() {
        return elements(VALIDATION_ERROR).stream()
                .anyMatch(element -> element.isDisplayed() && !element.getText().isBlank());
    }
}
