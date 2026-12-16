package com.fakestore.stubs;

import com.fakestore.data.TestDataReader;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;

public final class StubContents {

    private StubContents() {
    }

    public static StubContent classpathJson(String resource) {
        return (response, status) -> json(response, status).withBody(TestDataReader.readRaw(resource));
    }

    public static StubContent bodyFile(String fileName) {
        return (response, status) -> json(response, status).withBodyFile(fileName);
    }

    public static StubContent raw(String body, String contentType) {
        return (response, status) -> response
                .withStatus(status)
                .withHeader("Content-Type", contentType)
                .withBody(body);
    }

    public static StubContent classpathJsonDelayed(String resource, int delayMs) {
        return (response, status) -> json(response, status)
                .withFixedDelay(delayMs)
                .withBody(TestDataReader.readRaw(resource));
    }

    private static ResponseDefinitionBuilder json(ResponseDefinitionBuilder response, int status) {
        return response
                .withStatus(status)
                .withHeader("Content-Type", "application/json");
    }
}
