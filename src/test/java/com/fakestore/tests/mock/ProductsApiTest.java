package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.ProductPatchPayload;
import com.fakestore.data.ProductQueryParams;
import com.fakestore.data.TestConfig;
import com.fakestore.data.TestDataDirectory;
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
@DisplayName("Товары")
class ProductsApiTest extends BaseWireMockTest {

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Каталог")
    @DisplayName("Клиент получает список товаров")
    void shouldReturnProductList(ProductsListExpectation expected) {
        products.stubGetAllProducts();
        products.getAllProducts();
        products.assertProductsList(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Карточка товара")
    @DisplayName("Клиент открывает товар по ID")
    void shouldReturnProductById(ProductDetailExpectation expected) {
        products.stubGetProductById(expected.getId());
        products.getProductById(expected.getId());
        products.assertProductDetail(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Категории")
    @DisplayName("Клиент запрашивает категории")
    void shouldReturnCategories(List<String> expectedCategories) {
        products.getCategories();
        products.assertCategories(expectedCategories);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Фильтрация")
    @DisplayName("Клиент фильтрует каталог query-параметрами")
    void shouldReturnFilteredProducts(ProductQueryParams query, ProductsQueryExpectation expected) {
        products.stubGetProductsWithQuery(query);
        products.getProductsWithQuery(query);
        products.assertFilteredProducts(query, expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Создание")
    @DisplayName("Клиент создаёт новый товар")
    void shouldCreateProduct(Product requestBody, ProductCreatedExpectation expected) {
        products.stubCreateProduct();
        products.createProduct(requestBody);
        products.assertProductCreated(expected);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Обновление")
    @DisplayName("Клиент обновляет товар (PUT и PATCH)")
    void shouldUpdateProduct(
            Product updateBody,
            ProductUpdateExpectation updateExpected,
            ProductPatchPayload patchBody) {
        products.stubUpdateProduct(updateExpected);
        products.updateProduct(updateBody, updateExpected);
        products.patchProduct(patchBody, updateExpected);
        products.assertProductUpdated(updateExpected);
        products.assertProductPatched(patchBody);
        products.verifyUpdateAndPatch(updateExpected, patchBody);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Удаление")
    @DisplayName("Клиент удаляет товар")
    void shouldDeleteProduct(ProductDeleteExpectation expected) {
        products.stubDeleteProduct(expected);
        products.deleteProduct(expected);
        products.assertProductDeleted(expected);
    }

    @ParameterizedTest(name = "id = {0}")
    @MethodSource("missingProductIds")
    @Story("Ошибки")
    @DisplayName("Запрос несуществующего товара")
    void shouldReturnNotFoundForMissingProduct(int missingId) {
        products.stubProductNotFound(missingId);
        products.requestProductById(missingId);
        products.assertProductNotFound(missingId);
    }

    @Test
    @TestDataDirectory("testdata/cases/products")
    @Story("Ошибки сервера")
    @DisplayName("Сбой при выборке по категории")
    void shouldHandleServerErrorForCategory(ProductServerErrorExpectation expected) {
        products.stubCategoryServerError(expected);
        products.getProductsByCategory(expected);
        products.assertCategoryServerError(expected);
    }

    static Stream<Integer> missingProductIds() {
        return TestConfig.get().getProducts().getMissingIds().stream();
    }
}
