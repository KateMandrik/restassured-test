package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.TestConfig;
import com.fakestore.data.expectations.UserCreatedExpectation;
import com.fakestore.data.expectations.UserProfileExpectation;
import com.fakestore.helpers.ResponseAssertions;
import com.fakestore.models.User;
import com.fakestore.stubs.UserStubs;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.equalTo;

public class UsersSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;

    public UsersSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
        this.config = config;
    }

    @Step("Подготавливаем заглушку GET /users/{userId}")
    public void stubGetUser(int userId) {
        UserStubs.stubGetUserById(wireMock, config, userId);
    }

    @Step("Выполняем GET /users/{userId}")
    public User getUserById(int userId) {
        return apiClient.getUserById(userId)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(User.class);
    }

    @Step("Проверяем профиль пользователя")
    public void assertUserProfile(User user, UserProfileExpectation expected) {
        ResponseAssertions.assertUserProfile(user, expected);
    }

    @Step("Подготавливаем заглушку POST /users")
    public void stubCreateUser(String username) {
        UserStubs.stubCreateUser(wireMock, config, username);
    }

    @Step("Выполняем POST /users")
    public void createUser(User body, UserCreatedExpectation expected) {
        apiClient.createUser(body)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()));
    }

    @Step("Проверяем тело запроса создания пользователя")
    public void verifyCreateUserRequest(UserCreatedExpectation expected) {
        wireMock.verify(postRequestedFor(urlEqualTo(expected.getWiremockPostPath()))
                .withRequestBody(matchingJsonPath("$.email", equalTo(expected.getEmailInRequest()))));
    }
}