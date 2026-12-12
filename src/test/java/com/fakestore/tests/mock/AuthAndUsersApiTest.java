package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.LoginScenario;
import com.fakestore.data.TestData;
import com.fakestore.models.User;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("mock")
@Epic("Fake Store API")
@Feature("Аутентификация и пользователи")
@DisplayName("Fake Store API — Auth & Users (WireMock + REST Assured)")
class AuthAndUsersApiTest extends BaseWireMockTest {

    @Test
    @Story("Успешный вход")
    @DisplayName("POST /auth/login возвращает JWT-токен при валидных учётных данных")
    void shouldLoginAndReturnJwtToken(
            @TestData("testdata/auth/login-success-scenario.json") LoginScenario scenario) {
        steps.auth.arrangeLoginStubs(
                scenario.getLogin().getUsername(),
                scenario.getStubPassword(),
                scenario.getExpectedToken());

        var response = steps.auth.loginValid(scenario.getLogin());
        steps.auth.assertLoginSuccess(
                response, scenario.getExpectedToken(), scenario.getLogin().getUsername());
    }

    @Test
    @Story("Неверные учётные данные")
    @DisplayName("POST /auth/login возвращает 401 при неверном пароле")
    void shouldReturn401ForInvalidCredentials(
            @TestData("testdata/auth/login-invalid-scenario.json") LoginScenario scenario) {
        steps.auth.arrangeLoginStubs(
                scenario.getLogin().getUsername(),
                scenario.getStubPassword(),
                scenario.getExpectedToken());
        steps.auth.loginWithWrongPassword(scenario.getLogin());
    }

    @Test
    @Story("Профиль пользователя")
    @DisplayName("GET /users/1 десериализует вложенные объекты Name, Address и Geolocation")
    void shouldReturnUserByIdWithNestedAddressAndGeo() {
        steps.users.arrangeUserByIdStub();
        User user = steps.users.getUserById(1);
        steps.users.assertUserNestedFields(user);
    }

    @Test
    @Story("Регистрация пользователя")
    @DisplayName("POST /users создаёт нового пользователя")
    void shouldCreateNewUser(@TestData("testdata/users/create-alice.json") User newUser) {
        steps.users.arrangeCreateUserStub();
        steps.users.createUser(newUser);
        steps.users.verifyCreateUserRequest();
    }
}