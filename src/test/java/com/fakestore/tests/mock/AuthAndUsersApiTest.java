package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.LoginScenario;
import com.fakestore.data.TestDataDirectory;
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
@DisplayName("Вход и пользователи")
class AuthAndUsersApiTest extends BaseWireMockTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("loginScenarios")
    @Story("Вход")
    @DisplayName("Пользователь входит в систему")
    void shouldAuthenticate(LoginScenario scenario) {
        auth.stubLoginEndpoints(scenario);
        auth.login(scenario);
        auth.assertLogin(scenario);
    }

    @Test
    @TestDataDirectory("testdata/cases/users")
    @Story("Профиль")
    @DisplayName("Клиент открывает профиль пользователя")
    void shouldReturnUserById(UserProfileExpectation expected) {
        users.stubGetUser(expected);
        users.getUserById(expected);
        users.assertUserProfile(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/users")
    @Story("Регистрация")
    @DisplayName("Клиент регистрирует пользователя")
    void shouldCreateUser(User requestBody, UserCreatedExpectation expected) {
        users.stubCreateUser(requestBody);
        users.createUser(requestBody);
        users.assertUserCreated(expected);
        users.verifyCreateUserRequest(expected);
    }

    static Stream<LoginScenario> loginScenarios() {
        return TestDataReader.readList("testdata/auth/login-scenarios.json", LoginScenario.class).stream();
    }
}
