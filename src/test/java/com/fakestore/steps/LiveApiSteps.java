package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.client.LiveCalls;
import com.fakestore.data.TestConfig;
import io.qameta.allure.Step;

import static org.hamcrest.Matchers.*;

public class LiveApiSteps {

    private final FakeStoreApiClient apiClient;
    private final TestConfig config;

    public LiveApiSteps(FakeStoreApiClient apiClient, TestConfig config) {
        this.apiClient = apiClient;
        this.config = config;
    }

    @Step("Выполняем GET /products на реальном API")
    public void getProducts() {
        LiveCalls.get(apiClient::getAllProducts)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].title", not(emptyOrNullString()));
    }

    @Step("Выполняем GET /products/categories на реальном API")
    public void getCategories() {
        LiveCalls.get(apiClient::getCategories)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("size()", greaterThanOrEqualTo(config.getLive().getMinCategoriesCount()));
    }
}