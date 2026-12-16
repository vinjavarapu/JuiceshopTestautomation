package io.juiceshop.qa.tests.hybrid;

import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.SearchResultsPage;
import io.juiceshop.qa.pages.api.JuiceShopApi;
import io.juiceshop.qa.pages.model.Product;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Contract")
@Feature("UI and API consistency")
public class UiApiConsistencyTest extends BaseTest {

    @Test(groups = "hybrid", description = "Search results rendered in the UI match the REST API payload")
    @Story("Search parity")
    @Severity(SeverityLevel.NORMAL)
    public void uiSearchResultsMatchApiPayload() {
        List<String> apiProductNames = new JuiceShopApi().searchProducts("apple").data().stream()
                .map(Product::name)
                .toList();

        SearchResultsPage results = new HomePage(driver()).open()
                .search("apple")
                .waitForResults();

        assertThat(results.resultNames())
                .as("UI results should mirror the API payload")
                .containsExactlyInAnyOrderElementsOf(apiProductNames);
    }
}
