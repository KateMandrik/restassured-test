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
@DisplayName("Live smoke (fakestoreapi.com)")
class FakeStoreLiveSmokeTest extends BaseLiveTest {

    @Test
    @Story("Каталог")
    @DisplayName("На проде доступен каталог товаров")
    void shouldReturnProductsFromLiveApi() {
        liveSteps.getProducts();
    }

    @Test
    @Story("Категории")
    @DisplayName("На проде доступны категории")
    void shouldReturnCategoriesFromLiveApi() {
        liveSteps.getCategories();
    }
}
