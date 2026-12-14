package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartListExpectation {
    private int listSize;
    private int userId;
    private int productLineCount;
    private int firstItemQuantity;

    public int getListSize() {
        return listSize;
    }

    public int getUserId() {
        return userId;
    }

    public int getProductLineCount() {
        return productLineCount;
    }

    public int getFirstItemQuantity() {
        return firstItemQuantity;
    }
}