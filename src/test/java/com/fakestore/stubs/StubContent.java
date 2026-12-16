package com.fakestore.stubs;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;

/**
 * Тело заглушки из разных источников приводится к одному ответу WireMock.
 */
public interface StubContent {

    ResponseDefinitionBuilder apply(ResponseDefinitionBuilder response, int status);
}
