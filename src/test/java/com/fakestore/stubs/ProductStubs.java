package com.fakestore.stubs;

import com.fakestore.data.ProductQueryParams;
import com.fakestore.data.TestConfig;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import java.util.Map;

public final class ProductStubs {

    private ProductStubs() {
    }

    public static void stubProductsWithQuery(WireMockExtension wm, TestConfig config, ProductQueryParams query) {
        WireMockResponses.stubJsonGetWithQuery(
                wm,
                "/products",
                Map.of(
                        "limit", String.valueOf(query.getLimit()),
                        "sort", query.getSort()),
                config.getStubResources().getProductsFiltered());
    }

    public static void stubUpdateProduct(WireMockExtension wm, TestConfig config, int productId) {
        WireMockResponses.stubJsonPut(wm, "/products/" + productId,
                config.getStubResources().getProductUpdate());
    }

    public static void stubPatchProduct(WireMockExtension wm, TestConfig config, int productId) {
        WireMockResponses.stubJsonPatch(wm, "/products/" + productId,
                config.getStubResources().getProductPatch());
    }

    public static void stubDeleteProduct(WireMockExtension wm, TestConfig config, int productId) {
        WireMockResponses.stubJsonDelete(wm, "/products/" + productId,
                config.getStubResources().getProductDelete());
    }

    public static void stubBrokenCategory(WireMockExtension wm, TestConfig config, String category) {
        WireMockResponses.stubErrorGet(
                wm,
                "/products/category/" + category,
                config.getHttpStatus().getServerError(),
                config.getProducts().getMinErrorDelayMs(),
                config.getStubResources().getErrorBrokenCategory());
    }
}