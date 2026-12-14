package com.fakestore.stubs;

import com.fakestore.data.TestConfig;
import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class UserStubs {

    private UserStubs() {
    }

    public static void stubGetUserById(WireMockExtension wm, TestConfig config, int userId) {
        WireMockResponses.stubJsonGet(wm, "/users/" + userId, config.getStubResources().getUsersById());
    }

    public static void stubCreateUser(WireMockExtension wm, TestConfig config, String username) {
        wm.stubFor(post(urlEqualTo("/users"))
                .withRequestBody(matchingJsonPath("$.username", equalTo(username)))
                .willReturn(okJson(TestDataReader.readRaw(config.getStubResources().getUsersCreateResponse()))));
    }
}