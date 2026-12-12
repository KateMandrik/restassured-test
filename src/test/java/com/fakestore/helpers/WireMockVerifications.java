package com.fakestore.helpers;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class WireMockVerifications {

    private WireMockVerifications() {
    }

    @Step("Проверяем, что был ровно {count} запрос(ов) GET {url}")
    public static void verifyGet(WireMockExtension wireMock, int count, String url) {
        wireMock.verify(count, getRequestedFor(urlEqualTo(url)));
    }

    @Step("Проверяем, что был запрос GET {url}")
    public static void verifyGet(WireMockExtension wireMock, String url) {
        wireMock.verify(getRequestedFor(urlEqualTo(url)));
    }

    @Step("Проверяем, что был запрос POST {url}")
    public static void verifyPost(WireMockExtension wireMock, String url) {
        wireMock.verify(postRequestedFor(urlEqualTo(url)));
    }

    @Step("Проверяем, что был ровно {count} запрос(ов) POST {url}")
    public static void verifyPost(WireMockExtension wireMock, int count, String url) {
        wireMock.verify(count, postRequestedFor(urlEqualTo(url)));
    }

    @Step("Проверяем, что был запрос DELETE {url}")
    public static void verifyDelete(WireMockExtension wireMock, String url) {
        wireMock.verify(deleteRequestedFor(urlEqualTo(url)));
    }

    @Step("Проверяем, что был запрос PUT {url}")
    public static void verifyPut(WireMockExtension wireMock, String url) {
        wireMock.verify(putRequestedFor(urlEqualTo(url)));
    }

    @Step("Проверяем, что был запрос PATCH {url} с телом JSON")
    public static void verifyPatchWithPrice(WireMockExtension wireMock, String url, String price) {
        wireMock.verify(patchRequestedFor(urlEqualTo(url))
                .withRequestBody(matchingJsonPath("$.price", equalTo(price))));
    }
}