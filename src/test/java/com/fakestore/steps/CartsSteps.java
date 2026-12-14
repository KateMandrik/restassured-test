package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.TestConfig;
import com.fakestore.data.expectations.CartByUserExpectation;
import com.fakestore.data.expectations.CartCreatedExpectation;
import com.fakestore.data.expectations.CartDeleteExpectation;
import com.fakestore.data.expectations.CartListExpectation;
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
    private final TestConfig config;

    public CartsSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
        this.config = config;
    }

    @Step("Подготавливаем заглушку GET /carts")
    public void stubGetAllCarts() {
        CartStubs.stubGetAllCarts(wireMock, config);
    }

    @Step("Выполняем GET /carts")
    public Cart[] getAllCarts(CartListExpectation expected) {
        return apiClient.getAllCarts()
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("size()", equalTo(expected.getListSize()))
                .extract()
                .as(Cart[].class);
    }

    @Step("Проверяем данные корзины в списке")
    public void assertCartInList(Cart[] carts, CartListExpectation expected) {
        ResponseAssertions.assertCartInList(carts[0], expected);
    }

    @Step("Подготавливаем заглушку GET /carts/user/{userId}")
    public void stubGetCartsByUser(int userId) {
        CartStubs.stubGetCartsByUser(wireMock, config, userId);
    }

    @Step("Выполняем GET /carts/user/{userId}")
    public void getCartsByUser(CartByUserExpectation expected) {
        apiClient.getCartsByUserId(expected.getUserId())
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("[0].id", equalTo(expected.getCartId()))
                .body("[0].userId", equalTo(expected.getUserId()))
                .body("[0].products[0].productId", equalTo(expected.getFirstProductId()));
        WireMockVerifications.verifyGet(wireMock, expected.getWiremockPath());
    }

    @Step("Подготавливаем заглушку POST /carts")
    public void stubCreateCart() {
        CartStubs.stubCreateCart(wireMock, config);
    }

    @Step("Выполняем POST /carts")
    public Cart createCart(Cart body) {
        return apiClient.createCart(body)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(Cart.class);
    }

    @Step("Проверяем созданную корзину")
    public void assertCartCreated(Cart created, CartCreatedExpectation expected) {
        ResponseAssertions.assertCartCreated(created, expected);
        WireMockVerifications.verifyPost(wireMock, expected.getWiremockPostCount(), expected.getWiremockPostPath());
    }

    @Step("Подготавливаем заглушку DELETE /carts/{cartId}")
    public void stubDeleteCart(int cartId) {
        CartStubs.stubDeleteCart(wireMock, config, cartId);
    }

    @Step("Выполняем DELETE /carts/{cartId}")
    public void deleteCart(CartDeleteExpectation expected) {
        apiClient.deleteCart(expected.getCartId())
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()));
        WireMockVerifications.verifyDelete(wireMock, expected.getWiremockDeletePath());
    }
}