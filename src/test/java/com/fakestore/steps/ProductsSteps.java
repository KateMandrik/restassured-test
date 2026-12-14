package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.ProductPatchPayload;
import com.fakestore.data.ProductQueryParams;
import com.fakestore.data.TestConfig;
import com.fakestore.data.expectations.ProductCreatedExpectation;
import com.fakestore.data.expectations.ProductDeleteExpectation;
import com.fakestore.data.expectations.ProductDetailExpectation;
import com.fakestore.data.expectations.ProductServerErrorExpectation;
import com.fakestore.data.expectations.ProductUpdateExpectation;
import com.fakestore.data.expectations.ProductsListExpectation;
import com.fakestore.data.expectations.ProductsQueryExpectation;
import com.fakestore.helpers.ResponseAssertions;
import com.fakestore.helpers.WireMockVerifications;
import com.fakestore.models.Product;
import com.fakestore.stubs.FakeStoreStubs;
import com.fakestore.stubs.ProductStubs;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.*;

public class ProductsSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;

    public ProductsSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
        this.config = config;
    }

    @Step("Подготавливаем заглушку GET /products")
    public void stubGetAllProducts() {
        FakeStoreStubs.stubGetAllProducts(wireMock, config);
    }

    @Step("Выполняем GET /products")
    public Response getAllProducts() {
        return apiClient.getAllProducts();
    }

    @Step("Проверяем список товаров")
    public void assertProductsList(Response response, ProductsListExpectation expected) {
        ResponseAssertions.assertProductsList(response, expected);
        WireMockVerifications.verifyGet(wireMock, expected.getWiremockGetCount(), expected.getWiremockPath());
    }

    @Step("Подготавливаем заглушку GET /products/{id}")
    public void stubGetProductById(int productId) {
        FakeStoreStubs.stubGetProductById(wireMock, config, productId);
    }

    @Step("Выполняем GET /products/{id}")
    public Product getProductById(int productId) {
        return apiClient.getProductById(productId)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(Product.class);
    }

    @Step("Проверяем карточку товара")
    public void assertProductDetail(Product product, ProductDetailExpectation expected) {
        ResponseAssertions.assertProductDetail(product, expected);
        WireMockVerifications.verifyGet(wireMock, expected.getWiremockPath());
    }

    @Step("Выполняем GET /products/categories")
    public List<String> getCategories(int expectedCount) {
        return apiClient.getCategories()
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("size()", equalTo(expectedCount))
                .extract()
                .jsonPath()
                .getList("$", String.class);
    }

    @Step("Проверяем список категорий")
    public void assertCategories(List<String> actual, List<String> expected) {
        ResponseAssertions.assertCategories(actual, expected);
    }

    @Step("Подготавливаем заглушку GET /products с query-параметрами")
    public void stubGetProductsWithQuery(ProductQueryParams query) {
        ProductStubs.stubProductsWithQuery(wireMock, config, query);
    }

    @Step("Выполняем GET /products с query-параметрами")
    public void getProductsWithQuery(ProductQueryParams query, ProductsQueryExpectation expected) {
        apiClient.getProductsWithParams(query.asMap())
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("size()", equalTo(expected.getResultSize()))
                .body("id", contains(expected.getProductIds().toArray(Integer[]::new)));

        wireMock.verify(getRequestedFor(urlPathEqualTo(expected.getWiremockPath()))
                .withQueryParam("limit", equalTo(String.valueOf(query.getLimit())))
                .withQueryParam("sort", equalTo(query.getSort())));
    }

    @Step("Подготавливаем заглушку POST /products")
    public void stubCreateProduct() {
        FakeStoreStubs.stubCreateProduct(wireMock, config);
    }

    @Step("Выполняем POST /products")
    public Product createProduct(Product body, ProductCreatedExpectation expected) {
        return apiClient.createProduct(body)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()))
                .extract()
                .as(Product.class);
    }

    @Step("Проверяем ответ и запрос создания товара")
    public void assertProductCreated(Product created, ProductCreatedExpectation expected) {
        ResponseAssertions.assertProductCreated(created, expected);
        wireMock.verify(postRequestedFor(urlEqualTo(expected.getWiremockPostPath()))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.title", equalTo(expected.getTitle())))
                .withRequestBody(matchingJsonPath("$.category", equalTo(expected.getCategory()))));
    }

    @Step("Подготавливаем заглушки PUT/PATCH для товара {productId}")
    public void stubUpdateProduct(int productId) {
        ProductStubs.stubUpdateProduct(wireMock, config, productId);
        ProductStubs.stubPatchProduct(wireMock, config, productId);
    }

    @Step("Выполняем PUT /products/{productId}")
    public void updateProduct(int productId, Product body, ProductUpdateExpectation expected) {
        apiClient.updateProduct(productId, body)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("title", is(expected.getTitle()))
                .body("price", is((float) expected.getPrice()));
    }

    @Step("Выполняем PATCH /products/{productId}")
    public void patchProduct(int productId, ProductPatchPayload patch) {
        apiClient.patchProduct(productId, patch.asMap())
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("price", is((float) patch.getPrice()));
    }

    @Step("Проверяем вызовы PUT и PATCH")
    public void verifyUpdateAndPatch(int productId, ProductPatchPayload patch) {
        WireMockVerifications.verifyPut(wireMock, "/products/" + productId);
        WireMockVerifications.verifyPatchWithPrice(
                wireMock, "/products/" + productId, String.valueOf(patch.getPrice()));
    }

    @Step("Подготавливаем заглушку DELETE /products/{productId}")
    public void stubDeleteProduct(int productId) {
        ProductStubs.stubDeleteProduct(wireMock, config, productId);
    }

    @Step("Выполняем DELETE /products/{productId}")
    public void deleteProduct(ProductDeleteExpectation expected) {
        apiClient.deleteProduct(expected.getProductId())
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()));
        WireMockVerifications.verifyDelete(wireMock, expected.getWiremockDeletePath());
    }

    @Step("Подготавливаем заглушку 404 для товара {productId}")
    public void stubProductNotFound(int productId) {
        FakeStoreStubs.stubGetProductNotFound(wireMock, config, productId);
    }

    @Step("Запрашиваем несуществующий товар {productId}")
    public void getProductExpectingNotFound(int productId) {
        apiClient.getProductById(productId)
                .then()
                .statusCode(config.getHttpStatus().getNotFound())
                .body("error", is(config.getMessages().getProductNotFound()))
                .body("id", is(productId));
    }

    @Step("Подготавливаем заглушку ошибки для категории")
    public void stubCategoryServerError(ProductServerErrorExpectation expected) {
        ProductStubs.stubBrokenCategory(wireMock, config, expected.getCategory());
    }

    @Step("Запрашиваем товары проблемной категории")
    public void getProductsByCategoryExpectingError(ProductServerErrorExpectation expected) {
        apiClient.getProductsByCategory(expected.getCategory())
                .then()
                .statusCode(expected.getStatus())
                .time(greaterThanOrEqualTo((long) expected.getMinDelayMs()))
                .body("message", is(expected.getMessage()));
    }
}