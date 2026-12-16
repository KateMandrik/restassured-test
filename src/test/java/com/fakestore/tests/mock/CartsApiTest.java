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
@DisplayName("Корзины")
class CartsApiTest extends BaseWireMockTest {

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("Список корзин")
    @DisplayName("Клиент получает список корзин")
    void shouldReturnCartList(CartListExpectation expected) {
        carts.stubGetAllCarts();
        carts.getAllCarts();
        carts.assertCartInList(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("Корзины пользователя")
    @DisplayName("Клиент смотрит корзины пользователя")
    void shouldReturnCartsByUser(CartByUserExpectation expected) {
        carts.stubGetCartsByUser(expected);
        carts.getCartsByUser(expected);
        carts.assertCartsByUser(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("Создание корзины")
    @DisplayName("Клиент создаёт корзину")
    void shouldCreateCart(Cart requestBody, CartCreatedExpectation expected) {
        carts.stubCreateCart(requestBody);
        carts.createCart(requestBody);
        carts.assertCartCreated(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/carts")
    @Story("Удаление корзины")
    @DisplayName("Клиент удаляет корзину")
    void shouldDeleteCart(CartDeleteExpectation expected) {
        carts.stubDeleteCart(expected);
        carts.deleteCart(expected);
        carts.assertCartDeleted(expected);
    }
}
