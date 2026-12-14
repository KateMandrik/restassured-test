package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductDeleteExpectation {
    private int productId;
    private int responseId;
    private String wiremockDeletePath;

    public int getProductId() {
        return productId;
    }

    public int getResponseId() {
        return responseId;
    }

    public String getWiremockDeletePath() {
        return wiremockDeletePath;
    }
}