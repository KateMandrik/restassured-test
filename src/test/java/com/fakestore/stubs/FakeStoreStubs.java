package com.fakestore.stubs;

import com.fakestore.data.TestConfig;
import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class FakeStoreStubs {

    private FakeStoreStubs() {
    }

    public static void stubGetAllProducts(WireMockExtension wm, TestConfig config) {
        WireMockResponses.stubJsonGetFromBodyFile(wm, "/products",
                config.getWiremockBodyFiles().getProductsList());
    }

    public static void stubGetProductById(WireMockExtension wm, TestConfig config, int productId) {
        WireMockResponses.stubJsonGetFromBodyFile(wm, "/products/" + productId,
                config.getWiremockBodyFiles().getProductById());
    }

    public static void stubGetProductNotFound(WireMockExtension wm, TestConfig config, int id) {
        String body = "{\"error\":\"" + config.getMessages().getProductNotFound() + "\",\"id\":" + id + "}";
        wm.stubFor(get(urlEqualTo("/products/" + id))
                .willReturn(aResponse()
                        .withStatus(config.getHttpStatus().getNotFound())
                        .withHeader("Content-Type", "application/json")
                        .withBody(body)));
    }

    public static void stubCreateProduct(WireMockExtension wm, TestConfig config) {
        wm.stubFor(post(urlEqualTo("/products"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.title"))
                .withRequestBody(matchingJsonPath("$.price"))
                .willReturn(aResponse()
                        .withStatus(config.getHttpStatus().getOk())
                        .withHeader("Content-Type", "application/json")
                        .withBody(TestDataReader.readRaw(config.getStubResources().getProductCreateResponse()))));
    }

    public static void stubLoginSuccess(WireMockExtension wm, TestConfig config,
                                        String username, String password, String token) {
        wm.stubFor(post(urlEqualTo("/auth/login"))
                .withRequestBody(matchingJsonPath("$.username", equalTo(username)))
                .withRequestBody(matchingJsonPath("$.password", equalTo(password)))
                .willReturn(aResponse()
                        .withStatus(config.getHttpStatus().getOk())
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"token\":\"" + token + "\"}")));
    }

    public static void stubLoginUnauthorized(WireMockExtension wm, TestConfig config) {
        wm.stubFor(post(urlEqualTo("/auth/login"))
                .atPriority(10)
                .willReturn(aResponse()
                        .withStatus(config.getHttpStatus().getUnauthorized())
                        .withHeader("Content-Type", "text/plain; charset=utf-8")
                        .withBody(TestDataReader.readRaw(config.getStubResources().getAuthUnauthorizedBody()))));
    }
}