package com.fakestore.tests;

import com.fakestore.client.FakeStoreApiClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

@Tag("live")
@DisplayName("Fake Store API — Live Smoke Tests (https://fakestoreapi.com)")
class FakeStoreLiveSmokeTest {

    private FakeStoreApiClient apiClient;

    @BeforeEach
    void setUp() {
        String baseUrl = System.getProperty("fakestore.baseUrl", "https://fakestoreapi.com");
        apiClient = new FakeStoreApiClient(baseUrl);
    }

    @Test
    @DisplayName("GET /products возвращает непустой список товаров с реального Fake Store API")
    void shouldGetProductsFromRealApi() {
        apiClient.getAllProducts()
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].title", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("GET /products/categories возвращает категории с реального Fake Store API")
    void shouldGetCategoriesFromRealApi() {
        apiClient.getCategories()
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(4));
    }
}
