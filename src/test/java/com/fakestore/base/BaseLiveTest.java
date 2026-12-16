package com.fakestore.base;

import com.fakestore.steps.LiveApiSteps;

public abstract class BaseLiveTest extends BaseApiTest {

    protected LiveApiSteps liveSteps;

    @Override
    protected String baseUrl() {
        return System.getProperty("fakestore.baseUrl", "https://fakestoreapi.com");
    }

    @Override
    protected void onClientReady() {
        liveSteps = new LiveApiSteps(apiClient, config);
    }
}
