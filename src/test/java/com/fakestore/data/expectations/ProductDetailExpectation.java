package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductDetailExpectation {
    private int id;
    private String category;
    private double price;
    private int ratingCount;
    private String wiremockPath;

    public int getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public String getWiremockPath() {
        return wiremockPath;
    }
}