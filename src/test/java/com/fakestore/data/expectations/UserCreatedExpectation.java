package com.fakestore.data.expectations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserCreatedExpectation {
    private int responseId;
    private String emailInRequest;
    private String wiremockPostPath;

    public int getResponseId() {
        return responseId;
    }

    public String getEmailInRequest() {
        return emailInRequest;
    }

    public String getWiremockPostPath() {
        return wiremockPostPath;
    }
}