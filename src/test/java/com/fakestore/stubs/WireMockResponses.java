package com.fakestore.stubs;

import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class WireMockResponses {

    private WireMockResponses() {
    }

    public static void stubJsonGet(WireMockExtension wm, String urlPath, String classpathJson) {
        wm.stubFor(get(urlEqualTo(urlPath))
                .willReturn(okJson(TestDataReader.readRaw(classpathJson))));
    }

    public static void stubJsonGetFromBodyFile(WireMockExtension wm, String urlPath, String bodyFile) {
        wm.stubFor(get(urlEqualTo(urlPath))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile(bodyFile)));
    }

    public static void stubJsonGetWithQuery(WireMockExtension wm, String urlPath, Map<String, String> queryParams,
                                            String classpathJson) {
        var mapping = get(urlPathEqualTo(urlPath));
        queryParams.forEach((key, value) -> mapping.withQueryParam(key, equalTo(value)));
        wm.stubFor(mapping.willReturn(okJson(TestDataReader.readRaw(classpathJson))));
    }

    public static void stubJsonPost(WireMockExtension wm, String urlPath, String classpathResponseJson) {
        wm.stubFor(post(urlEqualTo(urlPath))
                .willReturn(okJson(TestDataReader.readRaw(classpathResponseJson))));
    }

    public static void stubJsonPut(WireMockExtension wm, String urlPath, String classpathJson) {
        wm.stubFor(put(urlEqualTo(urlPath))
                .willReturn(okJson(TestDataReader.readRaw(classpathJson))));
    }

    public static void stubJsonPatch(WireMockExtension wm, String urlPath, String classpathJson) {
        wm.stubFor(patch(urlEqualTo(urlPath))
                .willReturn(okJson(TestDataReader.readRaw(classpathJson))));
    }

    public static void stubJsonDelete(WireMockExtension wm, String urlPath, String classpathJson) {
        wm.stubFor(delete(urlEqualTo(urlPath))
                .willReturn(okJson(TestDataReader.readRaw(classpathJson))));
    }

    public static void stubErrorGet(WireMockExtension wm, String urlPath, int status, int fixedDelayMs,
                                    String classpathJson) {
        wm.stubFor(get(urlEqualTo(urlPath))
                .willReturn(aResponse()
                        .withStatus(status)
                        .withFixedDelay(fixedDelayMs)
                        .withHeader("Content-Type", "application/json")
                        .withBody(TestDataReader.readRaw(classpathJson))));
    }

}