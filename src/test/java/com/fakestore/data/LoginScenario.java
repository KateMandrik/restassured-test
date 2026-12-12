package com.fakestore.data;

import com.fakestore.models.LoginRequest;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginScenario {

    private LoginRequest login;
    private String stubPassword;
    private String expectedToken;

    public LoginRequest getLogin() {
        return login;
    }

    public void setLogin(LoginRequest login) {
        this.login = login;
    }

    public String getStubPassword() {
        return stubPassword;
    }

    public void setStubPassword(String stubPassword) {
        this.stubPassword = stubPassword;
    }

    public String getExpectedToken() {
        return expectedToken;
    }

    public void setExpectedToken(String expectedToken) {
        this.expectedToken = expectedToken;
    }
}