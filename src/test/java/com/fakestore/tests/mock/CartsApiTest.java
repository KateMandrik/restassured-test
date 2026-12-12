package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.TestData;
import com.fakestore.models.Cart;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("mock")
@Epic("Fake Store API")
@Feature("Корзины (Carts)")
@DisplayName("Fake Store API — Carts (WireMock + REST Assured)")
class CartsApiTest extends BaseWireMockTest {

    @Test
    @Story("Классы эквивалентности — чтение")
    @DisplayName("Carts: чтение списка и выборка по userId")
    void cartReadEquivalenceClass() {
        steps.carts.verifyCartReadEquivalence();
    }

    @Test
    @Story("Изменение состояния")
    @DisplayName("Carts: создание и удаление корзины")
    void cartMutationEquivalenceClass(@TestData("testdata/carts/create-cart-request.json") Cart requestCart) {
        steps.carts.verifyCartMutationEquivalence(requestCart);
    }
}