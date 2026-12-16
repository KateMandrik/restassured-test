package com.fakestore.helpers;

import com.fakestore.data.expectations.CartCreatedExpectation;
import com.fakestore.data.expectations.CartListExpectation;
import com.fakestore.data.expectations.ProductCreatedExpectation;
import com.fakestore.data.expectations.ProductDetailExpectation;
import com.fakestore.data.expectations.ProductsListExpectation;
import com.fakestore.data.expectations.UserProfileExpectation;
import com.fakestore.models.Cart;
import com.fakestore.models.Product;
import com.fakestore.models.User;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public final class ResponseAssertions {

    private ResponseAssertions() {
    }

    @Step("Проверяем HTTP-статус {expectedStatus}")
    public static Response assertStatus(Response response, int expectedStatus) {
        response.then().statusCode(expectedStatus);
        return response;
    }

    @Step("Проверяем ответ GET /products по ожиданиям из resources")
    public static void assertProductsList(Response response, ProductsListExpectation expected) {
        response.then()
                .contentType(containsString("application/json"))
                .body("size()", equalTo(expected.getListSize()))
                .body("[0].id", equalTo(expected.getFirstProductId()))
                .body("[0].rating.rate", equalTo((float) expected.getFirstProductRating()));

        Product[] products = response.as(Product[].class);
        assertEquals(expected.getListSize(), products.length);
        assertEquals(expected.getLastProductCategory(), products[products.length - 1].getCategory());
    }

    @Step("Проверяем карточку товара по ожиданиям из resources")
    public static void assertProductDetail(Product product, ProductDetailExpectation expected) {
        assertAll(
                () -> assertEquals(expected.getId(), product.getId()),
                () -> assertEquals(expected.getCategory(), product.getCategory()),
                () -> assertEquals(expected.getPrice(), product.getPrice()),
                () -> assertNotNull(product.getRating()),
                () -> assertEquals(expected.getRatingCount(), product.getRating().getCount())
        );
    }

    @Step("Проверяем список категорий товаров")
    public static void assertCategories(List<String> categories, List<String> expected) {
        assertEquals(expected, categories);
    }

    @Step("Проверяем созданный товар по ожиданиям из resources")
    public static void assertProductCreated(Product created, ProductCreatedExpectation expected) {
        assertAll(
                () -> assertEquals(expected.getResponseId(), created.getId()),
                () -> assertEquals(expected.getTitle(), created.getTitle()),
                () -> assertEquals(expected.getPrice(), created.getPrice())
        );
    }

    @Step("Проверяем число корзин в списке")
    public static void assertCartListSize(int actualSize, CartListExpectation expected) {
        assertEquals(expected.getListSize(), actualSize);
    }

    @Step("Проверяем корзину в списке по ожиданиям из resources")
    public static void assertCartInList(Cart cart, CartListExpectation expected) {
        assertEquals(expected.getUserId(), cart.getUserId());
        assertEquals(expected.getProductLineCount(), cart.getProducts().size());
        assertEquals(expected.getFirstItemQuantity(), cart.getProducts().get(0).getQuantity());
    }

    @Step("Проверяем созданную корзину по ожиданиям из resources")
    public static void assertCartCreated(Cart created, CartCreatedExpectation expected) {
        assertAll(
                () -> assertEquals(expected.getId(), created.getId()),
                () -> assertEquals(expected.getUserId(), created.getUserId()),
                () -> assertEquals(expected.getProductLineCount(), CartLines.lineCount(created)),
                () -> assertEquals(expected.getTotalQuantity(), CartLines.totalQuantity(created))
        );
    }

    @Step("Проверяем профиль пользователя по ожиданиям из resources")
    public static void assertUserProfile(User user, UserProfileExpectation expected) {
        assertAll(
                () -> assertEquals(expected.getId(), user.getId()),
                () -> assertEquals(expected.getEmail(), user.getEmail()),
                () -> assertEquals(expected.getFirstName(), user.getName().getFirstname()),
                () -> assertEquals(expected.getCity(), user.getAddress().getCity()),
                () -> assertEquals(expected.getLongitude(), user.getAddress().getGeolocation().getLng())
        );
    }
}