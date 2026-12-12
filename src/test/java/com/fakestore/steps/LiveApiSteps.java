package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import io.qameta.allure.Step;

import static org.hamcrest.Matchers.*;

public class LiveApiSteps {

    private final FakeStoreApiClient apiClient;

    public LiveApiSteps(FakeStoreApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Step("Выполняем живой запрос GET /products к fakestoreapi.com")
    public void getProductsFromLiveApi() {
        apiClient.getAllProducts()
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].title", not(emptyOrNullString()));
    }

    @Step("Выполняем живой запрос GET /products/categories к fakestoreapi.com")
    public void getCategoriesFromLiveApi() {
        apiClient.getCategories()
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(4));
    }

    @Step("Дымовая проверка (happy path): каталог и категории на реальном API")
    public void verifyLiveCatalogSmoke() {
        getProductsFromLiveApi();
        getCategoriesFromLiveApi();
    }
}