package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.models.User;
import com.fakestore.stubs.UserStubs;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class UsersSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;

    public UsersSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
    }

    @Step("Настраиваем заглушку GET /users/1")
    public void arrangeUserByIdStub() {
        UserStubs.stubGetUser1(wireMock);
    }

    @Step("Выполняем GET /users/1")
    public User getUserById(int id) {
        return apiClient.getUserById(id)
                .then()
                .statusCode(200)
                .extract()
                .as(User.class);
    }

    @Step("Проверяем вложенные объекты пользователя (имя, адрес, геолокация)")
    public void assertUserNestedFields(User user) {
        assertAll(
                () -> assertEquals(1, user.getId()),
                () -> assertEquals("john@gmail.com", user.getEmail()),
                () -> assertEquals("john", user.getName().getFirstname()),
                () -> assertEquals("kilcoole", user.getAddress().getCity()),
                () -> assertEquals("81.1496", user.getAddress().getGeolocation().getLng())
        );
    }

    @Step("Настраиваем заглушку POST /users")
    public void arrangeCreateUserStub() {
        UserStubs.stubCreateUser(wireMock);
    }

    @Step("Создаём пользователя POST /users")
    public void createUser(User newUser) {
        apiClient.createUser(newUser)
                .then()
                .statusCode(200)
                .body("id", equalTo(11));
    }

    @Step("Проверяем тело запроса создания пользователя в WireMock")
    public void verifyCreateUserRequest() {
        wireMock.verify(postRequestedFor(urlEqualTo("/users"))
                .withRequestBody(matchingJsonPath("$.email", equalTo("alice@example.com"))));
    }

    @Step("Пользователи: чтение вложенной модели и создание записи")
    public void verifyUserReadAndCreateEquivalence(User newUser) {
        arrangeUserByIdStub();
        assertUserNestedFields(getUserById(1));
        arrangeCreateUserStub();
        createUser(newUser);
        verifyCreateUserRequest();
    }
}