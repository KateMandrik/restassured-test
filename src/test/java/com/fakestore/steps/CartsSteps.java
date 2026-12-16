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
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;

public class CartsSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;
    private Cart[] carts;
    private Cart created;
    private Response response;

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
    public void getAllCarts() {
        carts = apiClient.getAllCarts()
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(Cart[].class);
    }

    @Step("Проверяем данные корзины в списке")
    public void assertCartInList(CartListExpectation expected) {
        ResponseAssertions.assertCartListSize(carts.length, expected);
        ResponseAssertions.assertCartInList(carts[0], expected);
    }

    @Step("Подготавливаем заглушку GET /carts/user/{userId}")
    public void stubGetCartsByUser(CartByUserExpectation expected) {
        CartStubs.stubGetCartsByUser(wireMock, config, expected.getUserId());
    }

    @Step("Выполняем GET /carts/user/{userId}")
    public void getCartsByUser(CartByUserExpectation expected) {
        response = apiClient.getCartsByUserId(expected.getUserId());
    }

    @Step("Проверяем корзины пользователя")
    public void assertCartsByUser(CartByUserExpectation expected) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("[0].id", equalTo(expected.getCartId()))
                .body("[0].userId", equalTo(expected.getUserId()))
                .body("[0].products[0].productId", equalTo(expected.getFirstProductId()));
        WireMockVerifications.verifyGet(wireMock, expected.getWiremockPath());
    }

    @Step("Подготавливаем заглушку POST /carts")
    public void stubCreateCart(Cart requestBody) {
        CartStubs.stubCreateCart(wireMock, config, requestBody);
    }

    @Step("Выполняем POST /carts")
    public void createCart(Cart requestBody) {
        created = apiClient.createCart(requestBody)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(Cart.class);
    }

    @Step("Проверяем созданную корзину")
    public void assertCartCreated(CartCreatedExpectation expected) {
        ResponseAssertions.assertCartCreated(created, expected);
        WireMockVerifications.verifyPost(wireMock, expected.getWiremockPostCount(), expected.getWiremockPostPath());
    }

    @Step("Подготавливаем заглушку DELETE /carts/{cartId}")
    public void stubDeleteCart(CartDeleteExpectation expected) {
        CartStubs.stubDeleteCart(wireMock, config, expected.getCartId());
    }

    @Step("Выполняем DELETE /carts/{cartId}")
    public void deleteCart(CartDeleteExpectation expected) {
        response = apiClient.deleteCart(expected.getCartId());
    }

    @Step("Проверяем удаление корзины")
    public void assertCartDeleted(CartDeleteExpectation expected) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()));
        WireMockVerifications.verifyDelete(wireMock, expected.getWiremockDeletePath());
    }
}