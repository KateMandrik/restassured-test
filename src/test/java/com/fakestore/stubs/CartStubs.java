package com.fakestore.stubs;

import com.fakestore.data.TestConfig;
import com.fakestore.models.Cart;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

public final class CartStubs {

    private CartStubs() {
    }

    public static void stubGetAllCarts(WireMockExtension wm, TestConfig config) {
        WireMockResponses.stubJsonGet(wm, "/carts", config.getStubResources().getCartsAll());
    }

    public static void stubGetCartsByUser(WireMockExtension wm, TestConfig config, int userId) {
        WireMockResponses.stubJsonGet(wm, "/carts/user/" + userId, config.getStubResources().getCartsByUser());
    }

    public static void stubCreateCart(WireMockExtension wm, TestConfig config, Cart cart) {
        var mapping = post(urlEqualTo("/carts"))
                .withRequestBody(matchingJsonPath("$.userId", equalTo(String.valueOf(cart.getUserId()))));
        if (cart.getProducts() != null && !cart.getProducts().isEmpty()) {
            mapping.withRequestBody(matchingJsonPath(
                    "$.products[0].productId",
                    equalTo(String.valueOf(cart.getProducts().get(0).getProductId()))));
        }
        WireMockResponses.stub(
                wm,
                mapping,
                config.getHttpStatus().getOk(),
                StubContents.classpathJson(config.getStubResources().getCartsCreateResponse()));
    }

    public static void stubDeleteCart(WireMockExtension wm, TestConfig config, int cartId) {
        WireMockResponses.stubJsonDelete(wm, "/carts/" + cartId, config.getStubResources().getCartsDelete());
    }
}