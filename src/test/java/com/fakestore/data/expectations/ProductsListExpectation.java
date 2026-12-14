package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductsListExpectation {
    private int listSize;
    private int firstProductId;
    private double firstProductRating;
    private String lastProductCategory;
    private String wiremockPath;
    private int wiremockGetCount;

    public int getListSize() {
        return listSize;
    }

    public int getFirstProductId() {
        return firstProductId;
    }

    public double getFirstProductRating() {
        return firstProductRating;
    }

    public String getLastProductCategory() {
        return lastProductCategory;
    }

    public String getWiremockPath() {
        return wiremockPath;
    }

    public int getWiremockGetCount() {
        return wiremockGetCount;
    }
}