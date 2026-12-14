package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.LoginScenario;
import com.fakestore.data.TestConfig;
import com.fakestore.models.LoginRequest;
import com.fakestore.models.LoginResponse;
import com.fakestore.stubs.FakeStoreStubs;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AuthSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;

    public AuthSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
        this.config = config;
    }

    @Step("Подготавливаем заглушки POST /auth/login")
    public void stubLoginEndpoints(LoginScenario scenario) {
        FakeStoreStubs.stubLoginSuccess(
                wireMock,
                config,
                scenario.getLogin().getUsername(),
                scenario.getStubPassword(),
                scenario.getExpectedToken());
        FakeStoreStubs.stubLoginUnauthorized(wireMock, config);
    }

    @Step("Выполняем POST /auth/login")
    public LoginResponse login(LoginRequest request) {
        return apiClient.login(request)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("token", not(emptyOrNullString()))
                .extract()
                .as(LoginResponse.class);
    }

    @Step("Проверяем успешный ответ авторизации")
    public void assertLoginSuccess(LoginResponse response, LoginScenario scenario) {
        assertEquals(scenario.getExpectedToken(), response.getToken());
        wireMock.verify(postRequestedFor(urlEqualTo("/auth/login"))
                .withRequestBody(matchingJsonPath("$.username", equalTo(scenario.getLogin().getUsername()))));
    }

    @Step("Выполняем POST /auth/login и ожидаем отказ")
    public void loginExpectingUnauthorized(LoginRequest request) {
        apiClient.login(request)
                .then()
                .statusCode(config.getHttpStatus().getUnauthorized())
                .body(is(config.getMessages().getLoginFailed()));
    }
}