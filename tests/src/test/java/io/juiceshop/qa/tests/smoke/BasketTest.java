package io.juiceshop.qa.tests.smoke;

import io.juiceshop.qa.core.wait.Waits;
import io.juiceshop.qa.pages.BasketPage;
import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Commerce")
@Feature("Basket")
public class BasketTest extends BaseTest {

    @Test(groups = "smoke", description = "Adding a product increments the basket badge and the basket contents")
    @Story("Add product to basket")
    @Severity(SeverityLevel.BLOCKER)
    public void addingProductUpdatesTheBasket() {
        HomePage home = new HomePage(driver()).open();
        int countBefore = home.basketCount();

        home.addFirstProductToBasket();
        Waits.waitFor(driver(), Duration.ofSeconds(10))
                .until(ignored -> home.basketCount() > countBefore);

        assertThat(home.basketCount())
                .as("basket badge after adding one product")
                .isEqualTo(countBefore + 1);

        BasketPage basket = home.openBasket();
        assertThat(basket.isLoaded())
                .as("basket page should be open")
                .isTrue();
        assertThat(basket.itemCount())
                .as("rows in the basket table")
                .isEqualTo(1);
        assertThat(basket.itemNames())
                .as("basket line item")
                .isNotEmpty();
    }
}
