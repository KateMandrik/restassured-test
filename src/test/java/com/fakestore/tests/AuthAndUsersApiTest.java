package com.fakestore.tests;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.models.LoginRequest;
import com.fakestore.models.LoginResponse;
import com.fakestore.models.User;
import com.fakestore.stubs.FakeStoreStubs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("mock")
@DisplayName("Fake Store API — Auth & Users (WireMock + REST Assured)")
class AuthAndUsersApiTest extends BaseWireMockTest {

    @Test
    @DisplayName("POST /auth/login возвращает JWT-токен при валидных учётных данных")
    void shouldLoginAndReturnJwtToken() {
        String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.mock-token";
        FakeStoreStubs.stubLoginSuccess(wireMock, "mor_2314", "83r5^_", expectedToken);
        FakeStoreStubs.stubLoginUnauthorized(wireMock);

        LoginResponse response = apiClient.login(new LoginRequest("mor_2314", "83r5^_"))
                .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .extract()
                .as(LoginResponse.class);

        assertEquals(expectedToken, response.getToken());

        wireMock.verify(postRequestedFor(urlEqualTo("/auth/login"))
                .withRequestBody(matchingJsonPath("$.username", equalTo("mor_2314"))));
    }

    @Test
    @DisplayName("POST /auth/login возвращает 401 при неверном пароле")
    void shouldReturn401ForInvalidCredentials() {
        FakeStoreStubs.stubLoginSuccess(wireMock, "mor_2314", "83r5^_", "valid-token");
        FakeStoreStubs.stubLoginUnauthorized(wireMock);

        apiClient.login(new LoginRequest("mor_2314", "wrong_password"))
                .then()
                .statusCode(401)
                .body(is("username or password is incorrect"));
    }

    @Test
    @DisplayName("GET /users/1 десериализует вложенные объекты Name, Address и Geolocation")
    void shouldReturnUserByIdWithNestedAddressAndGeo() {
        wireMock.stubFor(get(urlEqualTo("/users/1"))
                .willReturn(okJson("""
                        {
                          "id": 1,
                          "email": "john@gmail.com",
                          "username": "johnd",
                          "name": {
                            "firstname": "john",
                            "lastname": "doe"
                          },
                          "address": {
                            "city": "kilcoole",
                            "street": "7835 new road",
                            "number": 3,
                            "zipcode": "12926-3874",
                            "geolocation": {
                              "lat": "-37.3159",
                              "long": "81.1496"
                            }
                          },
                          "phone": "1-570-236-7033"
                        }
                        """)));

        User user = apiClient.getUserById(1)
                .then()
                .statusCode(200)
                .extract()
                .as(User.class);

        assertAll(
                () -> assertEquals(1, user.getId()),
                () -> assertEquals("john@gmail.com", user.getEmail()),
                () -> assertEquals("john", user.getName().getFirstname()),
                () -> assertEquals("kilcoole", user.getAddress().getCity()),
                () -> assertEquals("81.1496", user.getAddress().getGeolocation().getLng())
        );
    }

    @Test
    @DisplayName("POST /users создаёт нового пользователя")
    void shouldCreateNewUser() {
        wireMock.stubFor(post(urlEqualTo("/users"))
                .withRequestBody(matchingJsonPath("$.username", equalTo("alice")))
                .willReturn(okJson("{\"id\": 11}")));

        User newUser = new User();
        newUser.setEmail("alice@example.com");
        newUser.setUsername("alice");
        newUser.setPassword("secret123");
        newUser.setName(new User.Name("Alice", "Smith"));

        apiClient.createUser(newUser)
                .then()
                .statusCode(200)
                .body("id", equalTo(11));

        wireMock.verify(postRequestedFor(urlEqualTo("/users"))
                .withRequestBody(matchingJsonPath("$.email", equalTo("alice@example.com"))));
    }
}
