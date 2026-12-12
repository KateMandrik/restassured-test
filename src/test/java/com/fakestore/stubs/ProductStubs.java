package com.fakestore.stubs;

import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class ProductStubs {

    private static final String STUBS = "testdata/stubs/";

    private ProductStubs() {
    }

    public static void stubProductsWithLimitAndSort(WireMockExtension wm) {
        wm.stubFor(get(urlPathEqualTo("/products"))
                .withQueryParam("limit", equalTo("2"))
                .withQueryParam("sort", equalTo("desc"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(TestDataReader.readRaw(STUBS + "products-filtered.json"))));
    }

    public static void stubUpdateProduct7(WireMockExtension wm) {
        wm.stubFor(put(urlEqualTo("/products/7"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "product-update-7.json"))));
    }

    public static void stubPatchProduct7(WireMockExtension wm) {
        wm.stubFor(patch(urlEqualTo("/products/7"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "product-patch-7.json"))));
    }

    public static void stubDeleteProduct6(WireMockExtension wm) {
        wm.stubFor(delete(urlEqualTo("/products/6"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "product-delete-6.json"))));
    }

    public static void stubBrokenCategory500(WireMockExtension wm) {
        wm.stubFor(get(urlEqualTo("/products/category/broken"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withFixedDelay(250)
                        .withHeader("Content-Type", "application/json")
                        .withBody(TestDataReader.readRaw(STUBS + "error-500-broken-category.json"))));
    }
}