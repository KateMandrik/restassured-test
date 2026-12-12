package com.fakestore.client;

import com.fakestore.models.Cart;
import com.fakestore.models.LoginRequest;
import com.fakestore.models.Product;
import com.fakestore.models.User;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class FakeStoreApiClient {

    private final RequestSpecification spec;

    public FakeStoreApiClient(String baseUri) {
        this.spec = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    // ---- Products ----

    public Response getAllProducts() {
        return given().spec(spec)
                .when()
                .get("/products");
    }

    public Response getProductsWithParams(Map<String, Object> queryParams) {
        return given().spec(spec)
                .queryParams(queryParams)
                .when()
                .get("/products");
    }

    public Response getProductById(int id) {
        return given().spec(spec)
                .pathParam("id", id)
                .when()
                .get("/products/{id}");
    }

    public Response getCategories() {
        return given().spec(spec)
                .when()
                .get("/products/categories");
    }

    public Response getProductsByCategory(String category) {
        return given().spec(spec)
                .pathParam("category", category)
                .when()
                .get("/products/category/{category}");
    }

    public Response createProduct(Product product) {
        return given().spec(spec)
                .body(product)
                .when()
                .post("/products");
    }

    public Response updateProduct(int id, Product product) {
        return given().spec(spec)
                .pathParam("id", id)
                .body(product)
                .when()
                .put("/products/{id}");
    }

    public Response patchProduct(int id, Map<String, Object> partialFields) {
        return given().spec(spec)
                .pathParam("id", id)
                .body(partialFields)
                .when()
                .patch("/products/{id}");
    }

    public Response deleteProduct(int id) {
        return given().spec(spec)
                .pathParam("id", id)
                .when()
                .delete("/products/{id}");
    }

    // ---- Carts ----

    public Response getAllCarts() {
        return given().spec(spec)
                .when()
                .get("/carts");
    }

    public Response getCartById(int id) {
        return given().spec(spec)
                .pathParam("id", id)
                .when()
                .get("/carts/{id}");
    }

    public Response getCartsByUserId(int userId) {
        return given().spec(spec)
                .pathParam("userId", userId)
                .when()
                .get("/carts/user/{userId}");
    }

    public Response createCart(Cart cart) {
        return given().spec(spec)
                .body(cart)
                .when()
                .post("/carts");
    }

    public Response deleteCart(int id) {
        return given().spec(spec)
                .pathParam("id", id)
                .when()
                .delete("/carts/{id}");
    }

    // ---- Auth & Users ----

    public Response login(LoginRequest loginRequest) {
        return given().spec(spec)
                .body(loginRequest)
                .when()
                .post("/auth/login");
    }

    public Response getAllUsers() {
        return given().spec(spec)
                .when()
                .get("/users");
    }

    public Response getUserById(int id) {
        return given().spec(spec)
                .pathParam("id", id)
                .when()
                .get("/users/{id}");
    }

    public Response createUser(User user) {
        return given().spec(spec)
                .body(user)
                .when()
                .post("/users");
    }
}
