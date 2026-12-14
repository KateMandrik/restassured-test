package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.data.TestConfig;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

public class StepsFacade {

    public final ProductsSteps products;
    public final CartsSteps carts;
    public final AuthSteps auth;
    public final UsersSteps users;
    public final LiveApiSteps live;

    public StepsFacade(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        this.products = new ProductsSteps(apiClient, wireMock, config);
        this.carts = new CartsSteps(apiClient, wireMock, config);
        this.auth = new AuthSteps(apiClient, wireMock, config);
        this.users = new UsersSteps(apiClient, wireMock, config);
        this.live = new LiveApiSteps(apiClient, config);
    }

    public static StepsFacade forMock(FakeStoreApiClient apiClient, WireMockExtension wireMock, TestConfig config) {
        return new StepsFacade(apiClient, wireMock, config);
    }
}