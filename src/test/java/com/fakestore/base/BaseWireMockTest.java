package com.fakestore.base;

import com.fakestore.client.FakeStoreApiClient;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

public abstract class BaseWireMockTest {

    @RegisterExtension
    protected static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig()
                    .dynamicPort()
                    .usingFilesUnderDirectory("src/test/resources"))
            .build();

    protected FakeStoreApiClient apiClient;

    @BeforeEach
    void initClient() {
        apiClient = new FakeStoreApiClient(wireMock.baseUrl());
    }
}
