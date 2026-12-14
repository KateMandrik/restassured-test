package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductsQueryExpectation {
    private int resultSize;
    private List<Integer> productIds;
    private String wiremockPath;

    public int getResultSize() {
        return resultSize;
    }

    public List<Integer> getProductIds() {
        return productIds;
    }

    public String getWiremockPath() {
        return wiremockPath;
    }
}