package io.juiceshop.qa.tests.smoke;

import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.LoginPage;
import io.juiceshop.qa.tests.BaseTest;
import io.juiceshop.qa.tests.data.TestData;
import io.juiceshop.qa.tests.data.Users;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Identity")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(groups = "smoke", description = "A registered customer can sign in")
    @Story("Successful login")
    @Severity(SeverityLevel.BLOCKER)
    public void validCredentialsSignTheCustomerIn() {
        Users.Credentials admin = TestData.users().admin();

        HomePage home = new LoginPage(driver()).open().login(admin.email(), admin.password());

        assertThat(home.isLoggedIn())
                .as("session cookie should exist after login")
                .isTrue();
        assertThat(home.loggedInUser())
                .as("account menu should show the signed-in user")
                .contains(admin.email());
    }

    @Test(groups = "smoke", description = "Wrong credentials are rejected with a visible error")
    @Story("Rejected login")
    @Severity(SeverityLevel.CRITICAL)
    public void invalidCredentialsAreRejected() {
        Users.Credentials invalid = TestData.users().invalid();

        LoginPage loginPage = new LoginPage(driver()).open()
                .loginExpectingFailure(invalid.email(), invalid.password());

        assertThat(loginPage.errorMessage())
                .as("login error message")
                .containsIgnoringCase("Invalid email or password");
    }
}
