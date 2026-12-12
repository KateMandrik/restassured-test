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
    @Story("Получение списка корзин")
    @DisplayName("GET /carts возвращает список корзин")
    void shouldReturnAllCarts() {
        steps.carts.arrangeAllCartsStub();
        Cart[] carts = steps.carts.getAllCarts();
        steps.carts.assertFirstCart(carts);
    }

    @Test
    @Story("Корзины пользователя")
    @DisplayName("GET /carts/user/{userId} возвращает корзины конкретного пользователя")
    void shouldReturnCartsForSpecificUser() {
        steps.carts.arrangeCartsByUserStub();
        steps.carts.getCartsByUser2();
    }

    @Test
    @Story("Создание корзины")
    @DisplayName("POST /carts создаёт корзину с массивом товаров")
    void shouldCreateNewCart(@TestData("testdata/carts/create-cart-request.json") Cart requestCart) {
        steps.carts.arrangeCreateCartStub();
        Cart created = steps.carts.createCart(requestCart);
        steps.carts.assertCreatedCart(created);
    }

    @Test
    @Story("Удаление корзины")
    @DisplayName("DELETE /carts/6 удаляет корзину")
    void shouldDeleteCart() {
        steps.carts.arrangeDeleteCartStub();
        steps.carts.deleteCart6();
    }
}