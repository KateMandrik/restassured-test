package com.fakestore.helpers;

import com.fakestore.models.Cart;
import com.fakestore.models.Product;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public final class ResponseAssertions {

    private ResponseAssertions() {
    }

    @Step("Проверяем HTTP-статус {expectedStatus}")
    public static Response assertStatus(Response response, int expectedStatus) {
        response.then().statusCode(expectedStatus);
        return response;
    }

    @Step("Проверяем список товаров: размер = {expectedSize}, категория последнего элемента = {lastCategory}")
    public static void assertProductsList(Response response, int expectedSize, String lastCategory) {
        response.then()
                .contentType(containsString("application/json"))
                .body("size()", equalTo(expectedSize))
                .body("[0].id", equalTo(1))
                .body("[0].rating.rate", equalTo(3.9f));

        Product[] products = response.as(Product[].class);
        assertEquals(expectedSize, products.length);
        assertEquals(lastCategory, products[products.length - 1].getCategory());
    }

    @Step("Проверяем карточку товара с идентификатором {expectedId}")
    public static void assertProductById(Product product, int expectedId, String category, double price, int ratingCount) {
        assertAll(
                () -> assertEquals(expectedId, product.getId()),
                () -> assertEquals(category, product.getCategory()),
                () -> assertEquals(price, product.getPrice()),
                () -> assertNotNull(product.getRating()),
                () -> assertEquals(ratingCount, product.getRating().getCount())
        );
    }

    @Step("Проверяем список категорий товаров")
    public static void assertCategories(List<String> categories, List<String> expected) {
        assertTrue(categories.containsAll(expected));
    }

    @Step("Проверяем созданный товар: название и цена")
    public static void assertCreatedProduct(Product created, String title, double price) {
        assertEquals(title, created.getTitle());
        assertEquals(price, created.getPrice());
    }

    @Step("Проверяем корзины: userId и количество позиций")
    public static void assertCartItems(Cart cart, int userId, int productLineCount, int firstItemQuantity) {
        assertEquals(userId, cart.getUserId());
        assertEquals(productLineCount, cart.getProducts().size());
        assertEquals(firstItemQuantity, cart.getProducts().get(0).getQuantity());
    }

    @Step("Проверяем созданную корзину")
    public static void assertCreatedCart(Cart created, int id, int userId, int productLineCount) {
        assertAll(
                () -> assertEquals(id, created.getId()),
                () -> assertEquals(userId, created.getUserId()),
                () -> assertEquals(productLineCount, created.getProducts().size())
        );
    }
}