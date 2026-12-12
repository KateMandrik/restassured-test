package com.fakestore.stubs;

import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class CartStubs {

    private static final String STUBS = "testdata/stubs/";

    private CartStubs() {
    }

    public static void stubGetAllCarts(WireMockExtension wm) {
        wm.stubFor(get(urlEqualTo("/carts"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "carts-all.json"))));
    }

    public static void stubGetCartsByUser2(WireMockExtension wm) {
        wm.stubFor(get(urlEqualTo("/carts/user/2"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "carts-by-user-2.json"))));
    }

    public static void stubCreateCart(WireMockExtension wm) {
        wm.stubFor(post(urlEqualTo("/carts"))
                .withRequestBody(matchingJsonPath("$.userId", equalTo("5")))
                .withRequestBody(matchingJsonPath("$.products[0].productId", equalTo("10")))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "carts-create-response.json"))));
    }

    public static void stubDeleteCart6(WireMockExtension wm) {
        wm.stubFor(delete(urlEqualTo("/carts/6"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "carts-delete-6.json"))));
    }
}