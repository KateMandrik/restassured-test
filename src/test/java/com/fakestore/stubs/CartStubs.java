package com.fakestore.stubs;

import com.fakestore.data.TestConfig;
import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class CartStubs {

    private CartStubs() {
    }

    public static void stubGetAllCarts(WireMockExtension wm, TestConfig config) {
        WireMockResponses.stubJsonGet(wm, "/carts", config.getStubResources().getCartsAll());
    }

    public static void stubGetCartsByUser(WireMockExtension wm, TestConfig config, int userId) {
        WireMockResponses.stubJsonGet(wm, "/carts/user/" + userId, config.getStubResources().getCartsByUser());
    }

    public static void stubCreateCart(WireMockExtension wm, TestConfig config) {
        wm.stubFor(post(urlEqualTo("/carts"))
                .withRequestBody(matchingJsonPath("$.userId", equalTo("5")))
                .withRequestBody(matchingJsonPath("$.products[0].productId", equalTo("10")))
                .willReturn(okJson(TestDataReader.readRaw(config.getStubResources().getCartsCreateResponse()))));
    }

    public static void stubDeleteCart(WireMockExtension wm, TestConfig config, int cartId) {
        WireMockResponses.stubJsonDelete(wm, "/carts/" + cartId, config.getStubResources().getCartsDelete());
    }
}