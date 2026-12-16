package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.LoginScenario;
import com.fakestore.data.TestConfig;
import com.fakestore.helpers.WireMockVerifications;
import com.fakestore.stubs.FakeStoreStubs;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.hamcrest.Matchers.is;

public class AuthSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;
    private Response response;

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
    public void login(LoginScenario scenario) {
        response = apiClient.login(scenario.getLogin());
    }

    @Step("Проверяем результат входа")
    public void assertLogin(LoginScenario scenario) {
        if (scenario.isSuccessful()) {
            assertLoginSuccess(scenario);
        } else {
            assertLoginRejected();
        }
    }

    @Step("Проверяем успешный ответ авторизации")
    public void assertLoginSuccess(LoginScenario scenario) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("token", is(scenario.getExpectedToken()));
        wireMock.verify(postRequestedFor(urlEqualTo("/auth/login"))
                .withRequestBody(matchingJsonPath("$.username", equalTo(scenario.getLogin().getUsername()))));
    }

    @Step("Проверяем отказ в авторизации")
    public void assertLoginRejected() {
        response.then()
                .statusCode(config.getHttpStatus().getUnauthorized())
                .body(is(config.getMessages().getLoginFailed()));
        WireMockVerifications.verifyPost(wireMock, "/auth/login");
    }
}