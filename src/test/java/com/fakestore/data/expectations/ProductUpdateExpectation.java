package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductUpdateExpectation {
    private int productId;
    private String title;
    private double price;
    private String wiremockPutPath;

    public int getProductId() {
        return productId;
    }

    public String getTitle() {
        return title;
    }

    public double getPrice() {
        return price;
    }

    public String getWiremockPutPath() {
        return wiremockPutPath;
    }
}