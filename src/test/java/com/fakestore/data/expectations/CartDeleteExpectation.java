package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartDeleteExpectation {
    private int cartId;
    private int responseId;
    private String wiremockDeletePath;

    public int getCartId() {
        return cartId;
    }

    public int getResponseId() {
        return responseId;
    }

    public String getWiremockDeletePath() {
        return wiremockDeletePath;
    }
}