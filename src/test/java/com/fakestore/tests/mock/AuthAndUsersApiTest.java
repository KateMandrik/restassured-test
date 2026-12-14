package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.LoginScenario;
import com.fakestore.data.TestData;
import com.fakestore.data.TestDataReader;
import com.fakestore.data.expectations.UserCreatedExpectation;
import com.fakestore.data.expectations.UserProfileExpectation;
import com.fakestore.models.User;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

@Tag("mock")
@Epic("Fake Store API")
@Feature("Аутентификация и пользователи")
@DisplayName("Fake Store API — Auth & Users (WireMock + REST Assured)")
class AuthAndUsersApiTest extends BaseWireMockTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("loginScenarios")
    @Story("POST /auth/login")
    @DisplayName("Авторизация: успех и отказ")
    void shouldAuthenticate(LoginScenario scenario) {
        steps.auth.stubLoginEndpoints(scenario);

        if (scenario.isSuccessful()) {
            var response = steps.auth.login(scenario.getLogin());
            steps.auth.assertLoginSuccess(response, scenario);
        } else {
            steps.auth.loginExpectingUnauthorized(scenario.getLogin());
        }
    }

    @Test
    @Story("GET /users/{id}")
    @DisplayName("Профиль пользователя с вложенными объектами")
    void shouldReturnUserById(@TestData("testdata/expected/user-profile.json") UserProfileExpectation expected) {
        steps.users.stubGetUser(expected.getId());
        User user = steps.users.getUserById(expected.getId());
        steps.users.assertUserProfile(user, expected);
    }

    @Test
    @Story("POST /users")
    @DisplayName("Создание пользователя")
    void shouldCreateUser(
            @TestData("testdata/users/create-alice.json") User requestBody,
            @TestData("testdata/expected/user-created.json") UserCreatedExpectation expected) {
        steps.users.stubCreateUser(requestBody.getUsername());
        steps.users.createUser(requestBody, expected);
        steps.users.verifyCreateUserRequest(expected);
    }

    static Stream<LoginScenario> loginScenarios() {
        return TestDataReader.readList("testdata/auth/login-scenarios.json", LoginScenario.class).stream();
    }
}