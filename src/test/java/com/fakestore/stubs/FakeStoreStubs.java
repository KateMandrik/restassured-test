package com.fakestore.stubs;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class FakeStoreStubs {

    private FakeStoreStubs() {
    }

    public static void stubGetAllProducts(WireMockExtension wm) {
        wm.stubFor(get(urlEqualTo("/products"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("products-list.json")));
    }

    public static void stubGetProductById1(WireMockExtension wm) {
        wm.stubFor(get(urlEqualTo("/products/1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("product-1.json")));
    }

    public static void stubGetProductNotFound(WireMockExtension wm, int id) {
        wm.stubFor(get(urlEqualTo("/products/" + id))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"Product not found\",\"id\":" + id + "}")));
    }

    public static void stubCreateProduct(WireMockExtension wm) {
        wm.stubFor(post(urlEqualTo("/products"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.title"))
                .withRequestBody(matchingJsonPath("$.price"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "id": 21,
                                  "title": "Mechanical Keyboard",
                                  "price": 129.99,
                                  "description": "Compact 75% mechanical keyboard",
                                  "image": "https://fakestoreapi.com/img/keyboard.jpg",
                                  "category": "electronics"
                                }
                                """)));
    }

    public static void stubLoginSuccess(WireMockExtension wm, String username, String password, String token) {
        wm.stubFor(post(urlEqualTo("/auth/login"))
                .withRequestBody(matchingJsonPath("$.username", equalTo(username)))
                .withRequestBody(matchingJsonPath("$.password", equalTo(password)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"token\":\"" + token + "\"}")));
    }

    public static void stubLoginUnauthorized(WireMockExtension wm) {
        wm.stubFor(post(urlEqualTo("/auth/login"))
                .atPriority(10)
                .willReturn(aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "text/plain; charset=utf-8")
                        .withBody("username or password is incorrect")));
    }
}
