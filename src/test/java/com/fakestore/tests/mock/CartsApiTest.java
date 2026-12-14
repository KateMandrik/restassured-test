package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.TestDataDirectory;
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
    @TestDataDirectory("testdata/cases/carts")
    @Story("GET /carts")
    @DisplayName("Список корзин")
    void shouldReturnCartList(CartListExpectation expected) {
        steps.carts.stubGetAllCarts();
        Cart[] carts = steps.carts.getAllCarts(expected);
        steps.carts.assertCartInList(carts, expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("GET /carts/user/{userId}")
    @DisplayName("Корзины пользователя")
    void shouldReturnCartsByUser(CartByUserExpectation expected) {
        steps.carts.stubGetCartsByUser(expected.getUserId());
        steps.carts.getCartsByUser(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("POST /carts")
    @DisplayName("Создание корзины")
    void shouldCreateCart(Cart requestBody, CartCreatedExpectation expected) {
        steps.carts.stubCreateCart();
        Cart created = steps.carts.createCart(requestBody);
        steps.carts.assertCartCreated(created, expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("DELETE /carts")
    @DisplayName("Удаление корзины")
    void shouldDeleteCart(CartDeleteExpectation expected) {
        steps.carts.stubDeleteCart(expected.getCartId());
        steps.carts.deleteCart(expected);
    }
}