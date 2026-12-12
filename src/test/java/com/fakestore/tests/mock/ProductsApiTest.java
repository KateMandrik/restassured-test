package com.fakestore.tests.mock;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.data.ProductPatchPayload;
import com.fakestore.data.ProductQueryParams;
import com.fakestore.data.TestData;
import com.fakestore.models.Product;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

@Tag("mock")
@Epic("Fake Store API")
@Feature("Товары (Products)")
@DisplayName("Fake Store API — Products (WireMock + REST Assured)")
class ProductsApiTest extends BaseWireMockTest {

    @Test
    @Story("Классы эквивалентности — чтение")
    @DisplayName("Products: успешное чтение каталога (список, ID, категории, query)")
    void catalogReadEquivalenceClass(
            @TestData("testdata/expected/product-categories.json") List<String> expectedCategories,
            @TestData("testdata/products/query-limit-sort.json") ProductQueryParams queryParams) {
        steps.products.verifyCatalogReadEquivalence(expectedCategories, queryParams);
    }

    @Test
    @Story("CRUD")
    @DisplayName("Products: жизненный цикл товара POST → PUT → PATCH → DELETE")
    void productCrudLifecycle(
            @TestData("testdata/products/create-mechanical-keyboard.json") Product newProduct,
            @TestData("testdata/products/update-ring.json") Product updatePayload,
            @TestData("testdata/products/patch-price.json") ProductPatchPayload patchPayload) {
        steps.products.verifyProductCrudLifecycle(newProduct, updatePayload, patchPayload);
    }

    @Test
    @Story("Граничные значения и ошибки")
    @DisplayName("Products: 404 для отсутствующих ID и 500 с задержкой")
    void productErrorsAndBoundaries() {
        steps.products.verifyProductErrorAndBoundaryPartition(999, 1000);
    }
}