package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.LoginScenario;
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

    public AuthSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
    }

    @Step("Настраиваем заглушки успешного и неуспешного входа")
    public void arrangeLoginStubs(String username, String password, String token) {
        FakeStoreStubs.stubLoginSuccess(wireMock, username, password, token);
        FakeStoreStubs.stubLoginUnauthorized(wireMock);
    }

    @Step("Выполняем POST /auth/login с валидными учётными данными")
    public LoginResponse loginValid(LoginRequest request) {
        return apiClient.login(request)
                .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .extract()
                .as(LoginResponse.class);
    }

    @Step("Проверяем JWT-токен и тело запроса в WireMock")
    public void assertLoginSuccess(LoginResponse response, String expectedToken, String username) {
        assertEquals(expectedToken, response.getToken());
        wireMock.verify(postRequestedFor(urlEqualTo("/auth/login"))
                .withRequestBody(matchingJsonPath("$.username", equalTo(username))));
    }

    @Step("Выполняем POST /auth/login с неверным паролем")
    public void loginWithWrongPassword(LoginRequest request) {
        apiClient.login(request)
                .then()
                .statusCode(401)
                .body(is("username or password is incorrect"));
    }

    @Step("Проверяем класс эквивалентности авторизации (успех / отказ)")
    public void verifyLoginPartition(LoginScenario scenario) {
        arrangeLoginStubs(
                scenario.getLogin().getUsername(),
                scenario.getStubPassword(),
                scenario.getExpectedToken());

        if (scenario.isSuccessful()) {
            LoginResponse response = loginValid(scenario.getLogin());
            assertLoginSuccess(
                    response, scenario.getExpectedToken(), scenario.getLogin().getUsername());
        } else {
            loginWithWrongPassword(scenario.getLogin());
        }
    }
}