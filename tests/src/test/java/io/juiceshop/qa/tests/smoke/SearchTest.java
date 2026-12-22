package io.juiceshop.qa.tests.smoke;

import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.SearchResultsPage;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Storefront")
@Feature("Product search")
public class SearchTest extends BaseTest {

    @Test(groups = "smoke", description = "Searching for a known product returns matches")
    @Story("Search returns matches")
    @Severity(SeverityLevel.CRITICAL)
    public void searchReturnsMatchingProducts() {
        SearchResultsPage results = new HomePage(driver()).open()
                .search("apple")
                .waitForResults();

        assertThat(results.resultCount())
                .as("number of search results")
                .isGreaterThan(0);
        assertThat(results.resultNames())
                .as("every result should relate to the search term")
                .allMatch(name -> name.toLowerCase().contains("apple"));
    }

    @Test(groups = "smoke", description = "Searching for nonsense returns no products")
    @Story("Search with no matches")
    @Severity(SeverityLevel.NORMAL)
    public void searchWithoutMatchesReturnsEmptyState() {
        SearchResultsPage results = new HomePage(driver()).open()
                .search("zzz-no-such-product-zzz")
                .waitForResults();

        assertThat(results.resultCount())
                .as("no product should match a nonsense term")
                .isZero();
    }
}
