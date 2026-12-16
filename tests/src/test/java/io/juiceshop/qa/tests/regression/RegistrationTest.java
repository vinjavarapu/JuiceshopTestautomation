package io.juiceshop.qa.tests.regression;

import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.LoginPage;
import io.juiceshop.qa.pages.RegisterPage;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Identity")
@Feature("Registration")
public class RegistrationTest extends BaseTest {

    private static final String PASSWORD = "Str0ng!Passw0rd";

    @Test(groups = "regression", description = "A brand new customer can register and immediately sign in")
    @Story("Self-service registration")
    @Severity(SeverityLevel.CRITICAL)
    public void newCustomerCanRegisterAndSignIn() {
        String email = "qa-" + UUID.randomUUID() + "@example.com";

        LoginPage loginPage = new RegisterPage(driver()).open()
                .register(email, PASSWORD, "Blue")
                .awaitLoaded();

        assertThat(loginPage.isLoaded())
                .as("registration should redirect to the login page")
                .isTrue();

        HomePage home = loginPage.login(email, PASSWORD);

        assertThat(home.isLoggedIn())
                .as("newly registered customer should be signed in")
                .isTrue();
        assertThat(home.loggedInUser())
                .as("account menu should show the new customer")
                .contains(email);
    }
}
