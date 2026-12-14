package com.fakestore.base;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.TestConfig;
import com.fakestore.steps.LiveApiSteps;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseLiveTest {

    protected TestConfig config;
    protected FakeStoreApiClient apiClient;
    protected LiveApiSteps liveSteps;

    @BeforeEach
    void initLiveClient() {
        config = TestConfig.get();
        String baseUrl = System.getProperty("fakestore.baseUrl", "https://fakestoreapi.com");
        apiClient = new FakeStoreApiClient(baseUrl);
        liveSteps = new LiveApiSteps(apiClient, config);
    }
}