package com.fakestore.tests;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.models.Cart;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("mock")
@DisplayName("Fake Store API — Carts (WireMock + REST Assured)")
class CartsApiTest extends BaseWireMockTest {

    @Test
    @DisplayName("GET /carts возвращает список корзин")
    void shouldReturnAllCarts() {
        wireMock.stubFor(get(urlEqualTo("/carts"))
                .willReturn(okJson("""
                        [
                          {
                            "id": 1,
                            "userId": 1,
                            "date": "2020-03-02T00:00:00.000Z",
                            "products": [
                              {"productId": 1, "quantity": 4},
                              {"productId": 2, "quantity": 1}
                            ]
                          }
                        ]
                        """)));

        Cart[] carts = apiClient.getAllCarts()
                .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .extract()
                .as(Cart[].class);

        assertEquals(1, carts[0].getUserId());
        assertEquals(2, carts[0].getProducts().size());
        assertEquals(4, carts[0].getProducts().get(0).getQuantity());
    }

    @Test
    @DisplayName("GET /carts/user/{userId} возвращает корзины конкретного пользователя")
    void shouldReturnCartsForSpecificUser() {
        wireMock.stubFor(get(urlEqualTo("/carts/user/2"))
                .willReturn(okJson("""
                        [
                          {
                            "id": 3,
                            "userId": 2,
                            "date": "2020-03-01T00:00:00.000Z",
                            "products": [{"productId": 1, "quantity": 2}]
                          }
                        ]
                        """)));

        apiClient.getCartsByUserId(2)
                .then()
                .statusCode(200)
                .body("[0].id", equalTo(3))
                .body("[0].userId", equalTo(2))
                .body("[0].products[0].productId", equalTo(1));

        wireMock.verify(getRequestedFor(urlEqualTo("/carts/user/2")));
    }

    @Test
    @DisplayName("POST /carts создаёт корзину с массивом товаров")
    void shouldCreateNewCart() {
        wireMock.stubFor(post(urlEqualTo("/carts"))
                .withRequestBody(matchingJsonPath("$.userId", equalTo("5")))
                .withRequestBody(matchingJsonPath("$.products[0].productId", equalTo("10")))
                .willReturn(okJson("""
                        {
                          "id": 11,
                          "userId": 5,
                          "date": "2026-12-12",
                          "products": [
                            {"productId": 10, "quantity": 2},
                            {"productId": 3, "quantity": 1}
                          ]
                        }
                        """)));

        Cart requestCart = new Cart(
                5,
                "2026-12-12",
                List.of(
                        new Cart.CartItem(10, 2),
                        new Cart.CartItem(3, 1)
                )
        );

        Cart created = apiClient.createCart(requestCart)
                .then()
                .statusCode(200)
                .extract()
                .as(Cart.class);

        assertAll(
                () -> assertEquals(11, created.getId()),
                () -> assertEquals(5, created.getUserId()),
                () -> assertEquals(2, created.getProducts().size())
        );

        wireMock.verify(1, postRequestedFor(urlEqualTo("/carts")));
    }

    @Test
    @DisplayName("DELETE /carts/6 удаляет корзину")
    void shouldDeleteCart() {
        wireMock.stubFor(delete(urlEqualTo("/carts/6"))
                .willReturn(okJson("{\"id\": 6, \"userId\": 4}")));

        apiClient.deleteCart(6)
                .then()
                .statusCode(200)
                .body("id", equalTo(6));

        wireMock.verify(deleteRequestedFor(urlEqualTo("/carts/6")));
    }
}
