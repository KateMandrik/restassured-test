package com.fakestore.stubs;

import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

public final class WireMockResponses {

    private WireMockResponses() {
    }

    public static void stub(WireMockExtension wm, MappingBuilder request, int status, StubContent body) {
        wm.stubFor(request.willReturn(body.apply(aResponse(), status)));
    }

    public static void stubJsonGet(WireMockExtension wm, String urlPath, String classpathJson) {
        stub(wm, get(urlEqualTo(urlPath)), 200, StubContents.classpathJson(classpathJson));
    }

    public static void stubJsonGetFromBodyFile(WireMockExtension wm, String urlPath, String bodyFile) {
        stub(wm, get(urlEqualTo(urlPath)), 200, StubContents.bodyFile(bodyFile));
    }

    public static void stubJsonGetWithQuery(WireMockExtension wm, String urlPath, Map<String, String> queryParams,
                                            String classpathJson) {
        var mapping = get(urlPathEqualTo(urlPath));
        queryParams.forEach((key, value) -> mapping.withQueryParam(key, equalTo(value)));
        stub(wm, mapping, 200, StubContents.classpathJson(classpathJson));
    }

    public static void stubJsonPost(WireMockExtension wm, String urlPath, String classpathResponseJson) {
        stub(wm, post(urlEqualTo(urlPath)), 200, StubContents.classpathJson(classpathResponseJson));
    }

    public static void stubJsonPut(WireMockExtension wm, String urlPath, String classpathJson) {
        stub(wm, put(urlEqualTo(urlPath)), 200, StubContents.classpathJson(classpathJson));
    }

    public static void stubJsonPatch(WireMockExtension wm, String urlPath, String classpathJson) {
        stub(wm, patch(urlEqualTo(urlPath)), 200, StubContents.classpathJson(classpathJson));
    }

    public static void stubJsonDelete(WireMockExtension wm, String urlPath, String classpathJson) {
        stub(wm, delete(urlEqualTo(urlPath)), 200, StubContents.classpathJson(classpathJson));
    }

    public static void stubErrorGet(WireMockExtension wm, String urlPath, int status, int fixedDelayMs,
                                    String classpathJson) {
        stub(wm, get(urlEqualTo(urlPath)), status, StubContents.classpathJsonDelayed(classpathJson, fixedDelayMs));
    }
}
