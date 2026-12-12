package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.LoginScenario;
import com.fakestore.data.TestData;
import com.fakestore.data.TestDataReader;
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
    @MethodSource("loginEquivalenceScenarios")
    @Story("Классы эквивалентности — авторизация")
    @DisplayName("Auth: POST /auth/login — успех и отказ")
    void loginEquivalenceClass(LoginScenario scenario) {
        steps.auth.verifyLoginPartition(scenario);
    }

    @Test
    @Story("Пользователи")
    @DisplayName("Users: профиль с вложенными полями и создание пользователя")
    void userReadAndCreateEquivalence(@TestData("testdata/users/create-alice.json") User newUser) {
        steps.users.verifyUserReadAndCreateEquivalence(newUser);
    }

    static Stream<LoginScenario> loginEquivalenceScenarios() {
        return TestDataReader.readList("testdata/auth/login-scenarios.json", LoginScenario.class).stream();
    }
}