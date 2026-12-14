package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.TestConfig;
import com.fakestore.data.ProductPatchPayload;
import com.fakestore.data.ProductQueryParams;
import com.fakestore.data.TestData;
import com.fakestore.data.expectations.ProductCreatedExpectation;
import com.fakestore.data.expectations.ProductDeleteExpectation;
import com.fakestore.data.expectations.ProductDetailExpectation;
import com.fakestore.data.expectations.ProductServerErrorExpectation;
import com.fakestore.data.expectations.ProductUpdateExpectation;
import com.fakestore.data.expectations.ProductsListExpectation;
import com.fakestore.data.expectations.ProductsQueryExpectation;
import com.fakestore.models.Product;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

@Tag("mock")
@Epic("Fake Store API")
@Feature("Товары (Products)")
@DisplayName("Fake Store API — Products (WireMock + REST Assured)")
class ProductsApiTest extends BaseWireMockTest {

    @Test
    @Story("GET /products")
    @DisplayName("Список товаров: статус 200 и данные из заглушки")
    void shouldReturnProductList(@TestData("testdata/expected/products-list.json") ProductsListExpectation expected) {
        steps.products.stubGetAllProducts();
        Response response = steps.products.getAllProducts();
        steps.products.assertProductsList(response, expected);
    }

    @Test
    @Story("GET /products/{id}")
    @DisplayName("Товар по ID: десериализация модели")
    void shouldReturnProductById(@TestData("testdata/expected/product-detail.json") ProductDetailExpectation expected) {
        steps.products.stubGetProductById(expected.getId());
        Product product = steps.products.getProductById(expected.getId());
        steps.products.assertProductDetail(product, expected);
    }

    @Test
    @Story("GET /products/categories")
    @DisplayName("Категории: ответ из статического WireMock mapping")
    void shouldReturnCategories(@TestData("testdata/expected/product-categories.json") List<String> expectedCategories) {
        int expectedCount = expectedCategories.size();
        List<String> categories = steps.products.getCategories(expectedCount);
        steps.products.assertCategories(categories, expectedCategories);
    }

    @Test
    @Story("GET /products с query")
    @DisplayName("Фильтр limit/sort: query-параметры передаются в запрос")
    void shouldReturnFilteredProducts(
            @TestData("testdata/products/query-limit-sort.json") ProductQueryParams query,
            @TestData("testdata/expected/products-query-result.json") ProductsQueryExpectation expected) {
        steps.products.stubGetProductsWithQuery(query);
        steps.products.getProductsWithQuery(query, expected);
    }

    @Test
    @Story("POST /products")
    @DisplayName("Создание товара: тело запроса и ответ")
    void shouldCreateProduct(
            @TestData("testdata/products/create-mechanical-keyboard.json") Product requestBody,
            @TestData("testdata/expected/product-created.json") ProductCreatedExpectation expected) {
        steps.products.stubCreateProduct();
        Product created = steps.products.createProduct(requestBody, expected);
        steps.products.assertProductCreated(created, expected);
    }

    @Test
    @Story("PUT и PATCH /products")
    @DisplayName("Обновление товара: полное и частичное")
    void shouldUpdateProduct(
            @TestData("testdata/products/update-ring.json") Product updateBody,
            @TestData("testdata/expected/product-update.json") ProductUpdateExpectation updateExpected,
            @TestData("testdata/products/patch-price.json") ProductPatchPayload patchBody) {
        int productId = updateExpected.getProductId();

        steps.products.stubUpdateProduct(productId);
        steps.products.updateProduct(productId, updateBody, updateExpected);
        steps.products.patchProduct(productId, patchBody);
        steps.products.verifyUpdateAndPatch(productId, patchBody);
    }

    @Test
    @Story("DELETE /products")
    @DisplayName("Удаление товара")
    void shouldDeleteProduct(@TestData("testdata/expected/product-delete.json") ProductDeleteExpectation expected) {
        steps.products.stubDeleteProduct(expected.getProductId());
        steps.products.deleteProduct(expected);
    }

    @ParameterizedTest(name = "missing id = {0}")
    @MethodSource("missingProductIds")
    @Story("GET /products/{id} — 404")
    @DisplayName("Несуществующий товар возвращает 404")
    void shouldReturnNotFoundForMissingProduct(int missingId) {
        steps.products.stubProductNotFound(missingId);
        steps.products.getProductExpectingNotFound(missingId);
    }

    @Test
    @Story("Ошибки API")
    @DisplayName("Категория с ошибкой сервера: 500 и задержка")
    void shouldHandleServerErrorForCategory(
            @TestData("testdata/expected/product-server-error.json") ProductServerErrorExpectation expected) {
        steps.products.stubCategoryServerError(expected);
        steps.products.getProductsByCategoryExpectingError(expected);
    }

    static Stream<Integer> missingProductIds() {
        return TestConfig.get().getProducts().getMissingIds().stream();
    }
}