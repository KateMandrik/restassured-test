package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartCreatedExpectation {
    private int id;
    private int userId;
    private int productLineCount;
    private int totalQuantity;
    private String wiremockPostPath;
    private int wiremockPostCount;

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getProductLineCount() {
        return productLineCount;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public String getWiremockPostPath() {
        return wiremockPostPath;
    }

    public int getWiremockPostCount() {
        return wiremockPostCount;
    }
}