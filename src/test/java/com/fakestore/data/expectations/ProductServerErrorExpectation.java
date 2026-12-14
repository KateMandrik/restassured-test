package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductServerErrorExpectation {
    private String category;
    private int status;
    private int minDelayMs;
    private String message;

    public String getCategory() {
        return category;
    }

    public int getStatus() {
        return status;
    }

    public int getMinDelayMs() {
        return minDelayMs;
    }

    public String getMessage() {
        return message;
    }
}