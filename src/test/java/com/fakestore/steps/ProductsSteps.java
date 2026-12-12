package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.ProductPatchPayload;
import com.fakestore.data.ProductQueryParams;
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

    public ProductsSteps(FakeStoreApiClient apiClient, WireMockExtension wireMock) {
        this.apiClient = apiClient;
        this.wireMock = wireMock;
    }

    @Step("Настраиваем заглушку: GET /products возвращает список из файла")
    public void arrangeAllProductsStub() {
        FakeStoreStubs.stubGetAllProducts(wireMock);
    }

    @Step("Выполняем GET /products")
    public Response getAllProducts() {
        return apiClient.getAllProducts();
    }

    @Step("Проверяем ответ GET /products и фиксируем вызов в WireMock")
    public void assertAndVerifyAllProducts(Response response) {
        ResponseAssertions.assertProductsList(response, 3, "electronics");
        WireMockVerifications.verifyGet(wireMock, 1, "/products");
    }

    @Step("Настраиваем заглушку: GET /products/1")
    public void arrangeProductByIdStub() {
        FakeStoreStubs.stubGetProductById1(wireMock);
    }

    @Step("Выполняем GET /products/{id}")
    public Product getProductById(int id) {
        return apiClient.getProductById(id)
                .then()
                .statusCode(200)
                .extract()
                .as(Product.class);
    }

    @Step("Проверяем карточку товара и запрос в WireMock")
    public void assertProductById(Product product) {
        ResponseAssertions.assertProductById(product, 1, "men's clothing", 109.95, 120);
        WireMockVerifications.verifyGet(wireMock, "/products/1");
    }

    @Step("Выполняем GET /products/categories (статический маппинг из resources)")
    public List<String> getCategories() {
        return apiClient.getCategories()
                .then()
                .statusCode(200)
                .body("size()", equalTo(4))
                .extract()
                .jsonPath()
                .getList("$", String.class);
    }

    @Step("Проверяем набор категорий по ожидаемым данным из resources")
    public void assertExpectedCategories(List<String> categories, List<String> expected) {
        ResponseAssertions.assertCategories(categories, expected);
    }

    @Step("Настраиваем заглушку с query-параметрами limit и sort")
    public void arrangeProductsWithQueryParamsStub() {
        ProductStubs.stubProductsWithLimitAndSort(wireMock);
    }

    @Step("Выполняем GET /products с query-параметрами из тестовых данных")
    public void getProductsWithQueryParams(ProductQueryParams queryParams) {
        apiClient.getProductsWithParams(queryParams.asMap())
                .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("id", contains(20, 19));

        wireMock.verify(getRequestedFor(urlPathEqualTo("/products"))
                .withQueryParam("limit", equalTo(String.valueOf(queryParams.getLimit())))
                .withQueryParam("sort", equalTo(queryParams.getSort())));
    }

    @Step("Настраиваем заглушку POST /products")
    public void arrangeCreateProductStub() {
        FakeStoreStubs.stubCreateProduct(wireMock);
    }

    @Step("Создаём товар через POST /products")
    public Product createProduct(Product newProduct) {
        return apiClient.createProduct(newProduct)
                .then()
                .statusCode(200)
                .body("id", equalTo(21))
                .extract()
                .as(Product.class);
    }

    @Step("Проверяем создание товара и тело запроса в WireMock")
    public void assertCreateProduct(Product created) {
        ResponseAssertions.assertCreatedProduct(created, "Mechanical Keyboard", 129.99);
        wireMock.verify(postRequestedFor(urlEqualTo("/products"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.title", equalTo("Mechanical Keyboard")))
                .withRequestBody(matchingJsonPath("$.category", equalTo("electronics"))));
    }

    @Step("Настраиваем заглушки PUT и PATCH /products/7")
    public void arrangeUpdateProductStubs() {
        ProductStubs.stubUpdateProduct7(wireMock);
        ProductStubs.stubPatchProduct7(wireMock);
    }

    @Step("Обновляем товар PUT /products/7")
    public void updateProduct7(Product payload) {
        apiClient.updateProduct(7, payload)
                .then()
                .statusCode(200)
                .body("title", is("Updated Ring"))
                .body("price", is(49.99f));
    }

    @Step("Частично обновляем товар PATCH /products/7")
    public void patchProduct7(ProductPatchPayload patchPayload) {
        double price = patchPayload.getPrice();
        apiClient.patchProduct(7, patchPayload.asMap())
                .then()
                .statusCode(200)
                .body("price", is((float) price));
    }

    @Step("Проверяем вызовы PUT и PATCH в WireMock")
    public void verifyUpdateAndPatch(ProductPatchPayload patchPayload) {
        WireMockVerifications.verifyPut(wireMock, "/products/7");
        WireMockVerifications.verifyPatchWithPrice(
                wireMock, "/products/7", String.valueOf(patchPayload.getPrice()));
    }

    @Step("Настраиваем заглушку DELETE /products/6")
    public void arrangeDeleteProductStub() {
        ProductStubs.stubDeleteProduct6(wireMock);
    }

    @Step("Удаляем товар DELETE /products/6")
    public void deleteProduct6() {
        apiClient.deleteProduct(6)
                .then()
                .statusCode(200)
                .body("id", equalTo(6));
        WireMockVerifications.verifyDelete(wireMock, "/products/6");
    }

    @Step("Настраиваем заглушку 404 для товара id={missingId}")
    public void arrangeProductNotFoundStub(int missingId) {
        FakeStoreStubs.stubGetProductNotFound(wireMock, missingId);
    }

    @Step("Запрашиваем несуществующий товар GET /products/{id}")
    public void getMissingProduct(int missingId) {
        apiClient.getProductById(missingId)
                .then()
                .statusCode(404)
                .body("error", is("Product not found"))
                .body("id", is(missingId));
    }

    @Step("Настраиваем заглушку 500 и задержку для категории broken")
    public void arrangeServerErrorStub() {
        ProductStubs.stubBrokenCategory500(wireMock);
    }

    @Step("Запрашиваем товары категории broken и ожидаем ошибку сервера")
    public void getBrokenCategoryProducts() {
        apiClient.getProductsByCategory("broken")
                .then()
                .statusCode(500)
                .time(greaterThanOrEqualTo(200L))
                .body("message", is("Internal Server Error"));
    }

    @Step("Класс эквивалентности «успешное чтение»: список, ID, категории, query-параметры")
    public void verifyCatalogReadEquivalence(
            List<String> expectedCategories,
            ProductQueryParams queryParams) {
        arrangeAllProductsStub();
        assertAndVerifyAllProducts(getAllProducts());

        arrangeProductByIdStub();
        assertProductById(getProductById(1));

        assertExpectedCategories(getCategories(), expectedCategories);

        arrangeProductsWithQueryParamsStub();
        getProductsWithQueryParams(queryParams);
    }

    @Step("Жизненный цикл CRUD товара: POST → PUT → PATCH → DELETE")
    public void verifyProductCrudLifecycle(
            Product newProduct,
            Product updatePayload,
            ProductPatchPayload patchPayload) {
        arrangeCreateProductStub();
        assertCreateProduct(createProduct(newProduct));

        arrangeUpdateProductStubs();
        updateProduct7(updatePayload);
        patchProduct7(patchPayload);
        verifyUpdateAndPatch(patchPayload);

        arrangeDeleteProductStub();
        deleteProduct6();
    }

    @Step("Негативные сценарии: граничные ID (404) и сбой сервера (500, задержка)")
    public void verifyProductErrorAndBoundaryPartition(int... missingIds) {
        for (int missingId : missingIds) {
            arrangeProductNotFoundStub(missingId);
            getMissingProduct(missingId);
        }
        arrangeServerErrorStub();
        getBrokenCategoryProducts();
    }
}