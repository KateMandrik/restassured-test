package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.helpers.ResponseAssertions;
import com.fakestore.helpers.WireMockVerifications;
import com.fakestore.models.Cart;
import com.fakestore.stubs.CartStubs;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;

import static org.hamcrest.Matchers.equalTo;

public class CartsSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;

    public CartsSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
    }

    @Step("Настраиваем заглушку GET /carts")
    public void arrangeAllCartsStub() {
        CartStubs.stubGetAllCarts(wireMock);
    }

    @Step("Выполняем GET /carts")
    public Cart[] getAllCarts() {
        return apiClient.getAllCarts()
                .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .extract()
                .as(Cart[].class);
    }

    @Step("Проверяем данные первой корзины")
    public void assertFirstCart(Cart[] carts) {
        ResponseAssertions.assertCartItems(carts[0], 1, 2, 4);
    }

    @Step("Настраиваем заглушку GET /carts/user/2")
    public void arrangeCartsByUserStub() {
        CartStubs.stubGetCartsByUser2(wireMock);
    }

    @Step("Выполняем GET /carts/user/2")
    public void getCartsByUser2() {
        apiClient.getCartsByUserId(2)
                .then()
                .statusCode(200)
                .body("[0].id", equalTo(3))
                .body("[0].userId", equalTo(2))
                .body("[0].products[0].productId", equalTo(1));
        WireMockVerifications.verifyGet(wireMock, "/carts/user/2");
    }

    @Step("Настраиваем заглушку POST /carts")
    public void arrangeCreateCartStub() {
        CartStubs.stubCreateCart(wireMock);
    }

    @Step("Создаём корзину POST /carts")
    public Cart createCart(Cart requestCart) {
        return apiClient.createCart(requestCart)
                .then()
                .statusCode(200)
                .extract()
                .as(Cart.class);
    }

    @Step("Проверяем созданную корзину и вызов WireMock")
    public void assertCreatedCart(Cart created) {
        ResponseAssertions.assertCreatedCart(created, 11, 5, 2);
        WireMockVerifications.verifyPost(wireMock, 1, "/carts");
    }

    @Step("Настраиваем заглушку DELETE /carts/6")
    public void arrangeDeleteCartStub() {
        CartStubs.stubDeleteCart6(wireMock);
    }

    @Step("Удаляем корзину DELETE /carts/6")
    public void deleteCart6() {
        apiClient.deleteCart(6)
                .then()
                .statusCode(200)
                .body("id", equalTo(6));
        WireMockVerifications.verifyDelete(wireMock, "/carts/6");
    }

    @Step("Класс эквивалентности «чтение корзин»: коллекция и фильтр по userId")
    public void verifyCartReadEquivalence() {
        arrangeAllCartsStub();
        assertFirstCart(getAllCarts());
        arrangeCartsByUserStub();
        getCartsByUser2();
    }

    @Step("Изменение состояния: создание корзины и удаление")
    public void verifyCartMutationEquivalence(Cart requestCart) {
        arrangeCreateCartStub();
        assertCreatedCart(createCart(requestCart));
        arrangeDeleteCartStub();
        deleteCart6();
    }
}