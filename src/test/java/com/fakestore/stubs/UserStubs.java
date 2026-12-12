package com.fakestore.stubs;

import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public final class UserStubs {

    private static final String STUBS = "testdata/stubs/";

    private UserStubs() {
    }

    public static void stubGetUser1(WireMockExtension wm) {
        wm.stubFor(get(urlEqualTo("/users/1"))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "users-user-1.json"))));
    }

    public static void stubCreateUser(WireMockExtension wm) {
        wm.stubFor(post(urlEqualTo("/users"))
                .withRequestBody(matchingJsonPath("$.username", equalTo("alice")))
                .willReturn(okJson(TestDataReader.readRaw(STUBS + "users-create-response.json"))));
    }
}