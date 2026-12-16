package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.TestConfig;
import com.fakestore.data.expectations.UserCreatedExpectation;
import com.fakestore.data.expectations.UserProfileExpectation;
import com.fakestore.helpers.ResponseAssertions;
import com.fakestore.models.User;
import com.fakestore.stubs.UserStubs;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.hamcrest.Matchers.equalTo;

public class UsersSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;
    private User user;
    private Response response;

    public UsersSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
        this.config = config;
    }

    @Step("Подготавливаем заглушку GET /users/{id}")
    public void stubGetUser(UserProfileExpectation expected) {
        UserStubs.stubGetUserById(wireMock, config, expected.getId());
    }

    @Step("Выполняем GET /users/{id}")
    public void getUserById(UserProfileExpectation expected) {
        user = apiClient.getUserById(expected.getId())
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(User.class);
    }

    @Step("Проверяем профиль пользователя")
    public void assertUserProfile(UserProfileExpectation expected) {
        ResponseAssertions.assertUserProfile(user, expected);
    }

    @Step("Подготавливаем заглушку POST /users")
    public void stubCreateUser(User requestBody) {
        UserStubs.stubCreateUser(wireMock, config, requestBody.getUsername());
    }

    @Step("Выполняем POST /users")
    public void createUser(User requestBody) {
        response = apiClient.createUser(requestBody);
    }

    @Step("Проверяем ответ создания пользователя")
    public void assertUserCreated(UserCreatedExpectation expected) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()));
    }

    @Step("Проверяем тело запроса создания пользователя")
    public void verifyCreateUserRequest(UserCreatedExpectation expected) {
        wireMock.verify(postRequestedFor(urlEqualTo(expected.getWiremockPostPath()))
                .withRequestBody(matchingJsonPath("$.email", WireMock.equalTo(expected.getEmailInRequest()))));
    }
}