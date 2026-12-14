package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductCreatedExpectation {
    private int responseId;
    private String title;
    private double price;
    private String category;
    private String wiremockPostPath;

    public int getResponseId() {
        return responseId;
    }

    public String getTitle() {
        return title;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getWiremockPostPath() {
        return wiremockPostPath;
    }
}