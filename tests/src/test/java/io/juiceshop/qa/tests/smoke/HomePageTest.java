package io.juiceshop.qa.tests.smoke;

import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Storefront")
@Feature("Home page")
public class HomePageTest extends BaseTest {

    @Test(groups = "smoke", description = "The home page renders the product catalogue")
    @Story("Catalogue renders")
    @Severity(SeverityLevel.BLOCKER)
    public void homePageShowsProductCatalogue() {
        HomePage home = new HomePage(driver()).open();

        assertThat(home.isLoaded())
                .as("home page should be loaded")
                .isTrue();
        assertThat(home.productCount())
                .as("number of product tiles")
                .isGreaterThan(0);
        assertThat(home.productNames())
                .as("product names")
                .isNotEmpty()
                .doesNotContain("");
    }
}
