package com.fakestore.base;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.TestConfig;
import com.fakestore.data.TestDataExtension;
import com.fakestore.steps.StepsFacade;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@ExtendWith(TestDataExtension.class)
public abstract class BaseWireMockTest {

    @RegisterExtension
    protected static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig()
                    .dynamicPort()
                    .usingFilesUnderDirectory("src/test/resources"))
            .build();

    protected TestConfig config;
    protected FakeStoreApiClient apiClient;
    protected StepsFacade steps;

    @BeforeEach
    void initTestContext() {
        config = TestConfig.get();
        apiClient = new FakeStoreApiClient(wireMock.baseUrl());
        steps = StepsFacade.forMock(apiClient, wireMock, config);
    }
}