package com.fakestore.stubs;

import com.fakestore.data.TestConfig;
import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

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
        String body = TestDataReader.write(Map.of(
                "error", config.getMessages().getProductNotFound(),
                "id", id));
        WireMockResponses.stub(
                wm,
                get(urlEqualTo("/products/" + id)),
                config.getHttpStatus().getNotFound(),
                StubContents.raw(body, "application/json"));
    }

    public static void stubCreateProduct(WireMockExtension wm, TestConfig config) {
        WireMockResponses.stub(
                wm,
                post(urlEqualTo("/products"))
                        .withHeader("Content-Type", containing("application/json"))
                        .withRequestBody(matchingJsonPath("$.title"))
                        .withRequestBody(matchingJsonPath("$.price")),
                config.getHttpStatus().getOk(),
                StubContents.classpathJson(config.getStubResources().getProductCreateResponse()));
    }

    public static void stubLoginSuccess(WireMockExtension wm, TestConfig config,
                                        String username, String password, String token) {
        WireMockResponses.stub(
                wm,
                post(urlEqualTo("/auth/login"))
                        .withRequestBody(matchingJsonPath("$.username", equalTo(username)))
                        .withRequestBody(matchingJsonPath("$.password", equalTo(password))),
                config.getHttpStatus().getOk(),
                StubContents.raw(TestDataReader.write(Map.of("token", token)), "application/json"));
    }

    public static void stubLoginUnauthorized(WireMockExtension wm, TestConfig config) {
        WireMockResponses.stub(
                wm,
                post(urlEqualTo("/auth/login")).atPriority(10),
                config.getHttpStatus().getUnauthorized(),
                StubContents.raw(
                        TestDataReader.readRaw(config.getStubResources().getAuthUnauthorizedBody()).trim(),
                        "text/plain; charset=utf-8"));
    }
}
