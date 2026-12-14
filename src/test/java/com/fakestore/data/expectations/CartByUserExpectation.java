package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartByUserExpectation {
    private int userId;
    private int cartId;
    private int firstProductId;
    private String wiremockPath;

    public int getUserId() {
        return userId;
    }

    public int getCartId() {
        return cartId;
    }

    public int getFirstProductId() {
        return firstProductId;
    }

    public String getWiremockPath() {
        return wiremockPath;
    }
}