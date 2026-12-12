package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.ProductPatchPayload;
import com.fakestore.data.ProductQueryParams;
import com.fakestore.data.TestData;
import com.fakestore.models.Product;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

@Tag("mock")
@Epic("Fake Store API")
@Feature("Товары (Products)")
@DisplayName("Fake Store API — Products (WireMock + REST Assured)")
class ProductsApiTest extends BaseWireMockTest {

    @Test
    @Story("Получение списка товаров")
    @DisplayName("GET /products возвращает список товаров из __files/products-list.json")
    void shouldReturnAllProducts() {
        steps.products.arrangeAllProductsStub();
        Response response = steps.products.getAllProducts();
        steps.products.assertAndVerifyAllProducts(response);
    }

    @Test
    @Story("Получение товара по ID")
    @DisplayName("GET /products/1 возвращает товар по ID")
    void shouldReturnSingleProductById() {
        steps.products.arrangeProductByIdStub();
        Product product = steps.products.getProductById(1);
        steps.products.assertProductById(product);
    }

    @Test
    @Story("Список категорий")
    @DisplayName("GET /products/categories работает через JSON-маппинг из resources/mappings")
    void shouldReturnCategoriesFromStaticMapping(
            @TestData("testdata/expected/product-categories.json") List<String> expectedCategories) {
        var categories = steps.products.getCategories();
        steps.products.assertExpectedCategories(categories, expectedCategories);
    }

    @Test
    @Story("Фильтрация query-параметрами")
    @DisplayName("GET /products?limit=2&sort=desc проверяет передачу query-параметров")
    void shouldFilterProductsWithLimitAndSortQueryParams(
            @TestData("testdata/products/query-limit-sort.json") ProductQueryParams queryParams) {
        steps.products.arrangeProductsWithQueryParamsStub();
        steps.products.getProductsWithQueryParams(queryParams);
    }

    @Test
    @Story("Создание товара")
    @DisplayName("POST /products создаёт товар и проверяет JSON-тело запроса на стороне WireMock")
    void shouldCreateProductAndVerifyRequestBody(
            @TestData("testdata/products/create-mechanical-keyboard.json") Product newProduct) {
        steps.products.arrangeCreateProductStub();
        Product created = steps.products.createProduct(newProduct);
        steps.products.assertCreateProduct(created);
    }

    @Test
    @Story("Обновление товара")
    @DisplayName("PUT /products/7 и PATCH /products/7 обновляют данные товара")
    void shouldUpdateAndPatchProduct(
            @TestData("testdata/products/update-ring.json") Product updatePayload,
            @TestData("testdata/products/patch-price.json") ProductPatchPayload patchPayload) {
        steps.products.arrangeUpdateProductStubs();
        steps.products.updateProduct7(updatePayload);
        steps.products.patchProduct7(patchPayload);
        steps.products.verifyUpdateAndPatch(patchPayload);
    }

    @Test
    @Story("Удаление товара")
    @DisplayName("DELETE /products/6 удаляет товар")
    void shouldDeleteProduct() {
        steps.products.arrangeDeleteProductStub();
        steps.products.deleteProduct6();
    }

    @ParameterizedTest
    @ValueSource(ints = {999, 1000})
    @Story("Обработка 404")
    @DisplayName("GET /products/{id} возвращает 404 для несуществующего товара")
    void shouldHandle404WhenProductNotFound(int missingId) {
        steps.products.arrangeProductNotFoundStub(missingId);
        steps.products.getMissingProduct(missingId);
    }

    @Test
    @Story("Ошибки сервера и задержки")
    @DisplayName("WireMock позволяет эмулировать 500 Internal Server Error и сетевые задержки")
    void shouldHandle500ServerErrorAndDelayedResponse() {
        steps.products.arrangeServerErrorStub();
        steps.products.getBrokenCategoryProducts();
    }
}