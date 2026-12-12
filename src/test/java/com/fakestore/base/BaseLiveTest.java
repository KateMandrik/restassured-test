package com.fakestore.base;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.steps.LiveApiSteps;
import com.fakestore.steps.StepsFacade;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseLiveTest {

    protected FakeStoreApiClient apiClient;
    protected LiveApiSteps liveSteps;

    @BeforeEach
    void initLiveClient() {
        String baseUrl = System.getProperty("fakestore.baseUrl", "https://fakestoreapi.com");
        apiClient = new FakeStoreApiClient(baseUrl);
        liveSteps = StepsFacade.forLive(apiClient);
    }
}