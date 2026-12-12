package com.fakestore.tests;

import com.fakestore.base.BaseWireMockTest;
import com.fakestore.models.Product;
import com.fakestore.stubs.FakeStoreStubs;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("mock")
@DisplayName("Fake Store API — Products (WireMock + REST Assured)")
class ProductsApiTest extends BaseWireMockTest {

    @Test
    @DisplayName("GET /products возвращает список товаров из __files/products-list.json")
    void shouldReturnAllProducts() {
        FakeStoreStubs.stubGetAllProducts(wireMock);

        Response response = apiClient.getAllProducts();

        response.then()
                .statusCode(200)
                .contentType(containsString("application/json"))
                .body("size()", equalTo(3))
                .body("[0].id", equalTo(1))
                .body("[0].rating.rate", equalTo(3.9f));

        Product[] products = response.as(Product[].class);
        assertEquals(3, products.length);
        assertEquals("electronics", products[2].getCategory());

        wireMock.verify(1, getRequestedFor(urlEqualTo("/products")));
    }

    @Test
    @DisplayName("GET /products/1 возвращает товар по ID")
    void shouldReturnSingleProductById() {
        FakeStoreStubs.stubGetProductById1(wireMock);

        Product product = apiClient.getProductById(1)
                .then()
                .statusCode(200)
                .extract()
                .as(Product.class);

        assertAll(
                () -> assertEquals(1, product.getId()),
                () -> assertEquals("men's clothing", product.getCategory()),
                () -> assertEquals(109.95, product.getPrice()),
                () -> assertNotNull(product.getRating()),
                () -> assertEquals(120, product.getRating().getCount())
        );

        wireMock.verify(getRequestedFor(urlEqualTo("/products/1")));
    }

    @Test
    @DisplayName("GET /products/categories работает через JSON-маппинг из resources/mappings")
    void shouldReturnCategoriesFromStaticMapping() {
        List<String> categories = apiClient.getCategories()
                .then()
                .statusCode(200)
                .body("size()", equalTo(4))
                .extract()
                .jsonPath()
                .getList("$", String.class);

        assertTrue(categories.containsAll(List.of(
                "electronics", "jewelery", "men's clothing", "women's clothing"
        )));
    }

    @Test
    @DisplayName("GET /products?limit=2&sort=desc проверяет передачу query-параметров")
    void shouldFilterProductsWithLimitAndSortQueryParams() {
        wireMock.stubFor(get(urlPathEqualTo("/products"))
                .withQueryParam("limit", equalTo("2"))
                .withQueryParam("sort", equalTo("desc"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"id": 20, "title": "Item 20", "price": 12.99, "category": "women's clothing"},
                                  {"id": 19, "title": "Item 19", "price": 7.95, "category": "women's clothing"}
                                ]
                                """)));

        apiClient.getProductsWithParams(Map.of("limit", 2, "sort", "desc"))
                .then()
                .statusCode(200)
                .body("size()", equalTo(2))
                .body("id", contains(20, 19));

        wireMock.verify(getRequestedFor(urlPathEqualTo("/products"))
                .withQueryParam("limit", equalTo("2"))
                .withQueryParam("sort", equalTo("desc")));
    }

    @Test
    @DisplayName("POST /products создаёт товар и проверяет JSON-тело запроса на стороне WireMock")
    void shouldCreateProductAndVerifyRequestBody() {
        FakeStoreStubs.stubCreateProduct(wireMock);

        Product newProduct = new Product(
                "Mechanical Keyboard",
                129.99,
                "Compact 75% mechanical keyboard",
                "https://fakestoreapi.com/img/keyboard.jpg",
                "electronics"
        );

        Product created = apiClient.createProduct(newProduct)
                .then()
                .statusCode(200)
                .body("id", equalTo(21))
                .extract()
                .as(Product.class);

        assertEquals("Mechanical Keyboard", created.getTitle());
        assertEquals(129.99, created.getPrice());

        wireMock.verify(postRequestedFor(urlEqualTo("/products"))
                .withHeader("Content-Type", containing("application/json"))
                .withRequestBody(matchingJsonPath("$.title", equalTo("Mechanical Keyboard")))
                .withRequestBody(matchingJsonPath("$.category", equalTo("electronics"))));
    }

    @Test
    @DisplayName("PUT /products/7 и PATCH /products/7 обновляют данные товара")
    void shouldUpdateAndPatchProduct() {
        wireMock.stubFor(put(urlEqualTo("/products/7"))
                .willReturn(okJson("""
                        {"id": 7, "title": "Updated Ring", "price": 49.99, "category": "jewelery"}
                        """)));

        wireMock.stubFor(patch(urlEqualTo("/products/7"))
                .willReturn(okJson("""
                        {"id": 7, "title": "Updated Ring", "price": 39.99, "category": "jewelery"}
                        """)));

        Product updatePayload = new Product("Updated Ring", 49.99, "Gold plated", "https://img", "jewelery");
        apiClient.updateProduct(7, updatePayload)
                .then()
                .statusCode(200)
                .body("title", is("Updated Ring"))
                .body("price", is(49.99f));

        apiClient.patchProduct(7, Map.of("price", 39.99))
                .then()
                .statusCode(200)
                .body("price", is(39.99f));

        wireMock.verify(putRequestedFor(urlEqualTo("/products/7")));
        wireMock.verify(patchRequestedFor(urlEqualTo("/products/7"))
                .withRequestBody(matchingJsonPath("$.price", equalTo("39.99"))));
    }

    @Test
    @DisplayName("DELETE /products/6 удаляет товар")
    void shouldDeleteProduct() {
        wireMock.stubFor(delete(urlEqualTo("/products/6"))
                .willReturn(okJson("""
                        {"id": 6, "title": "Solid Gold Petite Micropave"}
                        """)));

        apiClient.deleteProduct(6)
                .then()
                .statusCode(200)
                .body("id", equalTo(6));

        wireMock.verify(deleteRequestedFor(urlEqualTo("/products/6")));
    }

    @ParameterizedTest
    @ValueSource(ints = {999, 1000})
    @DisplayName("GET /products/{id} возвращает 404 для несуществующего товара")
    void shouldHandle404WhenProductNotFound(int missingId) {
        FakeStoreStubs.stubGetProductNotFound(wireMock, missingId);

        apiClient.getProductById(missingId)
                .then()
                .statusCode(404)
                .body("error", is("Product not found"))
                .body("id", is(missingId));
    }

    @Test
    @DisplayName("WireMock позволяет эмулировать 500 Internal Server Error и сетевые задержки")
    void shouldHandle500ServerErrorAndDelayedResponse() {
        wireMock.stubFor(get(urlEqualTo("/products/category/broken"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withFixedDelay(250)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"message\":\"Internal Server Error\"}")));

        apiClient.getProductsByCategory("broken")
                .then()
                .statusCode(500)
                .time(greaterThanOrEqualTo(200L))
                .body("message", is("Internal Server Error"));
    }
}
