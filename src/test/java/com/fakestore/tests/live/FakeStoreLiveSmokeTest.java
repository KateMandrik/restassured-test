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
    @Story("Список товаров на проде")
    @DisplayName("GET /products возвращает непустой список товаров с реального Fake Store API")
    void shouldGetProductsFromRealApi() {
        liveSteps.getProductsFromLiveApi();
    }

    @Test
    @Story("Категории на проде")
    @DisplayName("GET /products/categories возвращает категории с реального Fake Store API")
    void shouldGetCategoriesFromRealApi() {
        liveSteps.getCategoriesFromLiveApi();
    }
}