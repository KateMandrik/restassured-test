package com.fakestore.tests.live;

import com.fakestore.base.BaseLiveTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("live")
@Epic("Fake Store API")
@Feature("Дымовые тесты на реальном API")
@DisplayName("Fake Store API — Live Smoke Tests (https://fakestoreapi.com)")
class FakeStoreLiveSmokeTest extends BaseLiveTest {

    @Test
    @Story("GET /products")
    @DisplayName("Live: каталог товаров доступен")
    void shouldReturnProductsFromLiveApi() {
        liveSteps.getProducts();
    }

    @Test
    @Story("GET /products/categories")
    @DisplayName("Live: категории доступны")
    void shouldReturnCategoriesFromLiveApi() {
        liveSteps.getCategories();
    }
}