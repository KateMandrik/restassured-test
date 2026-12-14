package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.TestData;
import com.fakestore.data.expectations.CartByUserExpectation;
import com.fakestore.data.expectations.CartCreatedExpectation;
import com.fakestore.data.expectations.CartDeleteExpectation;
import com.fakestore.data.expectations.CartListExpectation;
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
    @Story("GET /carts")
    @DisplayName("Список корзин")
    void shouldReturnCartList(@TestData("testdata/expected/cart-list.json") CartListExpectation expected) {
        steps.carts.stubGetAllCarts();
        Cart[] carts = steps.carts.getAllCarts(expected);
        steps.carts.assertCartInList(carts, expected);
    }

    @Test
    @Story("GET /carts/user/{userId}")
    @DisplayName("Корзины пользователя")
    void shouldReturnCartsByUser(@TestData("testdata/expected/cart-by-user.json") CartByUserExpectation expected) {
        steps.carts.stubGetCartsByUser(expected.getUserId());
        steps.carts.getCartsByUser(expected);
    }

    @Test
    @Story("POST /carts")
    @DisplayName("Создание корзины")
    void shouldCreateCart(
            @TestData("testdata/carts/create-cart-request.json") Cart requestBody,
            @TestData("testdata/expected/cart-created.json") CartCreatedExpectation expected) {
        steps.carts.stubCreateCart();
        Cart created = steps.carts.createCart(requestBody);
        steps.carts.assertCartCreated(created, expected);
    }

    @Test
    @Story("DELETE /carts")
    @DisplayName("Удаление корзины")
    void shouldDeleteCart(@TestData("testdata/expected/cart-delete.json") CartDeleteExpectation expected) {
        steps.carts.stubDeleteCart(expected.getCartId());
        steps.carts.deleteCart(expected);
    }
}