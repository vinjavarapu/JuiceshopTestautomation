package io.juiceshop.qa.tests.hybrid;

import io.juiceshop.qa.pages.api.JuiceShopApi;
import io.juiceshop.qa.pages.model.ProductSearchResponse;
import io.juiceshop.qa.tests.data.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API")
@Feature("Juice Shop REST API")
public class ProductApiTest {

    private final JuiceShopApi api = new JuiceShopApi();

    @Test(groups = "api", description = "The product search endpoint returns matching products")
    @Story("Product search endpoint")
    @Severity(SeverityLevel.CRITICAL)
    public void searchEndpointReturnsMatchingProducts() {
        ProductSearchResponse response = api.searchProducts("apple");

        assertThat(response.status()).isEqualTo("success");
        assertThat(response.data()).isNotEmpty();
        assertThat(response.data()).allSatisfy(product -> {
            String haystack = (String.valueOf(product.name()) + " " + String.valueOf(product.description()))
                    .toLowerCase();
            assertThat(haystack).contains("apple");
        });
    }

    @Test(groups = "api", description = "The login endpoint issues a JWT for valid credentials")
    @Story("Login endpoint")
    @Severity(SeverityLevel.BLOCKER)
    public void loginEndpointIssuesJwt() {
        var admin = TestData.users().admin();

        String token = api.loginAndGetToken(admin.email(), admin.password());

        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).as("JWT has three segments").hasSize(3);
    }
}
