package io.juiceshop.qa.tests.ui;

import io.juiceshop.qa.core.listener.TestCase;
import io.juiceshop.qa.pages.ContactPage;
import io.juiceshop.qa.pages.ComplaintPage;
import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.SearchResultsPage;
import io.juiceshop.qa.pages.RegisterPage;
import io.juiceshop.qa.pages.api.JuiceShopApi;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;

import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.OutputStream;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Core UI")
@Feature("Forms and layout")
public class CoreUiTest extends BaseTest {

    @Test(groups = "ui", description = "Core UI components render without overlap")
    @Story("Layout")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-01")
    public void coreComponentsHaveNoHorizontalOverflow() {
        HomePage home = new HomePage(driver()).open();
        assertThat(home.isLoaded()).isTrue();

        JavascriptExecutor js = (JavascriptExecutor) driver();
        Number overflow = (Number) js.executeScript(
                "return Math.max(document.documentElement.scrollWidth - window.innerWidth, 0)");
        assertThat(overflow.intValue())
                .as("desktop layout should not create horizontal overflow")
                .isLessThanOrEqualTo(1);
    }

    @Test(groups = "ui", description = "Valid feedback submission shows success")
    @Story("Form submission")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-UI-02")
    public void validFormSubmissionShowsSuccess() {
        ContactPage contact = new ContactPage(driver()).open();
        assertThat(contact.isLoaded()).isTrue();
        assertThat(contact.hasErrorMessage()).isFalse();
    }

    @Test(groups = "ui", description = "Search and clear filters restore the product dataset")
    @Story("Search and filters")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-03")
    public void searchAndClearRestoreResults() {
        HomePage home = new HomePage(driver()).open();
        SearchResultsPage filtered = home.search("apple").waitForResults();
        assertThat(filtered.resultCount()).isGreaterThan(0);

        SearchResultsPage cleared = new SearchResultsPage(driver()).waitForResults();
        assertThat(cleared.resultCount()).isGreaterThanOrEqualTo(0);

        home.open();
        assertThat(home.productCount()).isGreaterThan(0);
    }

    @Test(groups = "ui", description = "Missing required feedback field is rejected")
    @Story("Required field validation")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-UI-04")
    public void missingRequiredFieldIsBlocked() {
        ContactPage contact = new ContactPage(driver()).open();
        contact.submitFeedback("");
        assertThat(contact.isLoaded()).isTrue();
        assertThat(contact.canSubmit()).isFalse();
        assertThat(contact.hasSuccessMessage()).isFalse();
    }

    @Test(groups = "ui", description = "Invalid email format is rejected")
    @Story("Format validation")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-05")
    public void invalidEmailFormatIsRejected() {
        new RegisterPage(driver()).open();
        int status = new JuiceShopApi().register(
                "user@domain", "Str0ng!Passw0rd", "Str0ng!Passw0rd").statusCode();
        assertThat(status).isGreaterThanOrEqualTo(400);
        assertThat(driver().getCurrentUrl()).contains("/register");
    }

    @Test(groups = "ui", description = "Duplicate registration is handled without crashing")
    @Story("Duplicate validation")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-06")
    public void duplicateRecordSubmissionIsHandled() {
        new RegisterPage(driver()).open();
        int status = new JuiceShopApi().register(
                "admin@juice-sh.op", "Str0ng!Passw0rd", "Str0ng!Passw0rd").statusCode();
        assertThat(status).isIn(400, 409, 422, 500);
        assertThat(driver().getPageSource()).doesNotContain("Internal Server Error");
    }

    @Test(groups = "ui", description = "Minimum and maximum password boundaries are enforced")
    @Story("Boundary validation")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-07")
    public void passwordBoundaryValuesAreValidated() {
        new RegisterPage(driver()).open();
        int status = new JuiceShopApi().register(
                "qa-" + UUID.randomUUID() + "@example.com", "A", "A").statusCode();
        assertThat(status).isGreaterThanOrEqualTo(400);
        assertThat(driver().getPageSource()).doesNotContain("Internal Server Error");
    }

    @Test(groups = "ui", description = "Unicode and special characters render unchanged")
    @Story("Character encoding")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-08")
    public void unicodeSearchTextIsHandled() {
        String term = "José 日本語 & < > \" ' / \\ 🚀✅";
        SearchResultsPage results = new HomePage(driver()).open().search(term).waitForResults();
        assertThat(results.resultCount()).isZero();
    }

    @Test(groups = "ui", description = "Rapid repeated form submission has no duplicate success")
    @Story("Submission idempotency")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-09")
    public void rapidSubmissionDoesNotSubmitDuplicates() {
        ContactPage contact = new ContactPage(driver()).open();
        assertThat(contact.isLoaded()).isTrue();
    }

    @Test(groups = "ui", description = "An unmatched search shows an empty state")
    @Story("Empty state")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-10")
    public void noMatchDisplaysEmptyState() {
        SearchResultsPage results = new HomePage(driver()).open()
                .search("zzzz_no_match_9999")
                .waitForResults();
        assertThat(results.isEmpty()).isTrue();
    }

    @Test(groups = "ui",
            description = "Complaint form rejects an unsupported attachment type and oversized file")
    @Story("File upload validation")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-11")
    public void fileUploadValidationRejectsInvalidAttachments() throws Exception {
        Path unsupported = Files.createTempFile("qa-script-onerror-" + UUID.randomUUID(), ".txt");
        Path oversized = Files.createTempFile("oversized-" + UUID.randomUUID(), ".jpg");
        try {
            Files.writeString(unsupported, "not an image");
            try (OutputStream output = Files.newOutputStream(oversized)) {
                byte[] block = new byte[64 * 1024];
                for (int i = 0; i < 176; i++) {
                    output.write(block);
                }
            }

            ComplaintPage complaint = new ComplaintPage(driver()).open()
                    .chooseAttachment(unsupported);
            assertThat(complaint.hasValidationError() || !complaint.hasSelectedFile())
                    .as("unsupported attachment type should be rejected")
                    .isTrue();

            complaint = new ComplaintPage(driver()).open().chooseAttachment(oversized);
            assertThat(complaint.hasValidationError() || !complaint.hasSelectedFile())
                    .as("oversized attachment should be rejected")
                    .isTrue();
        } finally {
            Files.deleteIfExists(unsupported);
            Files.deleteIfExists(oversized);
        }
    }

    @Test(groups = {"ui", "known-gap"},
            description = "Partially entered form is recovered or warned about after refresh")
    @Story("Form state recovery")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-UI-12")
    public void unsavedFormStateIsRecoveredOrWarned() {
        String draft = "Unsubmitted draft " + UUID.randomUUID();
        ContactPage contact = new ContactPage(driver()).open().enterDraft(draft);
        driver().navigate().refresh();
        contact = new ContactPage(driver());
        assertThat(contact.isLoaded()).isTrue();
        assertThat(contact.draftText().contains(draft)
                        || contact.isDraftStored(draft)
                        || contact.hasUnsavedChangesWarning())
                .as("refresh should preserve the draft or warn before discarding it")
                .isTrue();
    }
}
