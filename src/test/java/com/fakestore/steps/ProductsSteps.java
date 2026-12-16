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
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

public class ProductsSteps {

    private final FakeStoreApiClient apiClient;
    private final WireMockExtension wireMock;
    private final TestConfig config;
    private Response response;
    private Response patchedResponse;
    private Product product;
    private List<String> categories;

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
    public void getAllProducts() {
        response = apiClient.getAllProducts();
    }

    @Step("Проверяем список товаров")
    public void assertProductsList(ProductsListExpectation expected) {
        ResponseAssertions.assertProductsList(response, expected);
        WireMockVerifications.verifyGet(wireMock, expected.getWiremockGetCount(), expected.getWiremockPath());
    }

    @Step("Подготавливаем заглушку GET /products/{id}")
    public void stubGetProductById(int productId) {
        FakeStoreStubs.stubGetProductById(wireMock, config, productId);
    }

    @Step("Выполняем GET /products/{id}")
    public void getProductById(int productId) {
        product = apiClient.getProductById(productId)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(Product.class);
    }

    @Step("Проверяем карточку товара")
    public void assertProductDetail(ProductDetailExpectation expected) {
        ResponseAssertions.assertProductDetail(product, expected);
        WireMockVerifications.verifyGet(wireMock, expected.getWiremockPath());
    }

    @Step("Выполняем GET /products/categories")
    public void getCategories() {
        categories = apiClient.getCategories()
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .jsonPath()
                .getList("$", String.class);
    }

    @Step("Проверяем список категорий")
    public void assertCategories(List<String> expectedCategories) {
        ResponseAssertions.assertCategories(categories, expectedCategories);
    }

    @Step("Подготавливаем заглушку GET /products с query-параметрами")
    public void stubGetProductsWithQuery(ProductQueryParams query) {
        ProductStubs.stubProductsWithQuery(wireMock, config, query);
    }

    @Step("Выполняем GET /products с query-параметрами")
    public void getProductsWithQuery(ProductQueryParams query) {
        response = apiClient.getProductsWithParams(query.asMap());
    }

    @Step("Проверяем отфильтрованный каталог")
    public void assertFilteredProducts(ProductQueryParams query, ProductsQueryExpectation expected) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("size()", equalTo(expected.getResultSize()))
                .body("id", contains(expected.getProductIds().toArray(Integer[]::new)));

        wireMock.verify(getRequestedFor(urlPathEqualTo(expected.getWiremockPath()))
                .withQueryParam("limit", WireMock.equalTo(String.valueOf(query.getLimit())))
                .withQueryParam("sort", WireMock.equalTo(query.getSort())));
    }

    @Step("Подготавливаем заглушку POST /products")
    public void stubCreateProduct() {
        FakeStoreStubs.stubCreateProduct(wireMock, config);
    }

    @Step("Выполняем POST /products")
    public void createProduct(Product requestBody) {
        product = apiClient.createProduct(requestBody)
                .then()
                .statusCode(config.getHttpStatus().getOk())
                .extract()
                .as(Product.class);
    }

    @Step("Проверяем ответ и запрос создания товара")
    public void assertProductCreated(ProductCreatedExpectation expected) {
        ResponseAssertions.assertProductCreated(product, expected);
        wireMock.verify(postRequestedFor(urlEqualTo(expected.getWiremockPostPath()))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.title", WireMock.equalTo(expected.getTitle())))
                .withRequestBody(matchingJsonPath("$.category", WireMock.equalTo(expected.getCategory()))));
    }

    @Step("Подготавливаем заглушки PUT/PATCH для товара")
    public void stubUpdateProduct(ProductUpdateExpectation updateExpected) {
        ProductStubs.stubUpdateProduct(wireMock, config, updateExpected.getProductId());
        ProductStubs.stubPatchProduct(wireMock, config, updateExpected.getProductId());
    }

    @Step("Выполняем PUT /products/{id}")
    public void updateProduct(Product updateBody, ProductUpdateExpectation updateExpected) {
        response = apiClient.updateProduct(updateExpected.getProductId(), updateBody);
    }

    @Step("Проверяем ответ PUT /products/{id}")
    public void assertProductUpdated(ProductUpdateExpectation updateExpected) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("title", is(updateExpected.getTitle()))
                .body("price", equalTo((float) updateExpected.getPrice()));
    }

    @Step("Выполняем PATCH /products/{id}")
    public void patchProduct(ProductPatchPayload patchBody, ProductUpdateExpectation updateExpected) {
        patchedResponse = apiClient.patchProduct(updateExpected.getProductId(), patchBody.asMap());
    }

    @Step("Проверяем ответ PATCH /products/{id}")
    public void assertProductPatched(ProductPatchPayload patchBody) {
        patchedResponse.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("price", equalTo((float) patchBody.getPrice()));
    }

    @Step("Проверяем вызовы PUT и PATCH")
    public void verifyUpdateAndPatch(ProductUpdateExpectation updateExpected, ProductPatchPayload patchBody) {
        WireMockVerifications.verifyPut(wireMock, "/products/" + updateExpected.getProductId());
        WireMockVerifications.verifyPatchWithPrice(
                wireMock, "/products/" + updateExpected.getProductId(), String.valueOf(patchBody.getPrice()));
    }

    @Step("Подготавливаем заглушку DELETE /products/{id}")
    public void stubDeleteProduct(ProductDeleteExpectation expected) {
        ProductStubs.stubDeleteProduct(wireMock, config, expected.getProductId());
    }

    @Step("Выполняем DELETE /products/{id}")
    public void deleteProduct(ProductDeleteExpectation expected) {
        response = apiClient.deleteProduct(expected.getProductId());
    }

    @Step("Проверяем удаление товара")
    public void assertProductDeleted(ProductDeleteExpectation expected) {
        response.then()
                .statusCode(config.getHttpStatus().getOk())
                .body("id", equalTo(expected.getResponseId()));
        WireMockVerifications.verifyDelete(wireMock, expected.getWiremockDeletePath());
    }

    @Step("Подготавливаем заглушку 404 для товара {productId}")
    public void stubProductNotFound(int productId) {
        FakeStoreStubs.stubGetProductNotFound(wireMock, config, productId);
    }

    @Step("Выполняем GET /products/{productId}")
    public void requestProductById(int productId) {
        response = apiClient.getProductById(productId);
    }

    @Step("Проверяем ответ 404 для товара {productId}")
    public void assertProductNotFound(int productId) {
        response.then()
                .statusCode(config.getHttpStatus().getNotFound())
                .body("error", is(config.getMessages().getProductNotFound()))
                .body("id", is(productId));
    }

    @Step("Подготавливаем заглушку ошибки для категории")
    public void stubCategoryServerError(ProductServerErrorExpectation expected) {
        ProductStubs.stubBrokenCategory(wireMock, config, expected.getCategory());
    }

    @Step("Выполняем GET /products/category/{category}")
    public void getProductsByCategory(ProductServerErrorExpectation expected) {
        response = apiClient.getProductsByCategory(expected.getCategory());
    }

    @Step("Проверяем ошибку выборки по категории")
    public void assertCategoryServerError(ProductServerErrorExpectation expected) {
        response.then()
                .statusCode(expected.getStatus())
                .time(greaterThanOrEqualTo((long) expected.getMinDelayMs()))
                .body("message", is(expected.getMessage()));
    }
}
