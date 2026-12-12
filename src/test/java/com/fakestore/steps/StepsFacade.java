package com.fakestore.steps;

import com.fakestore.client.FakeStoreApiClient;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

/**
 * Фасад шагов теста (паттерн Facade): единая точка доступа к доменным step-классам.
 */
public class StepsFacade {

    public final ProductsSteps products;
    public final CartsSteps carts;
    public final AuthSteps auth;
    public final UsersSteps users;
    public final LiveApiSteps live;

    public StepsFacade(FakeStoreApiClient apiClient, WireMockExtension wireMock) {
        this.products = new ProductsSteps(apiClient, wireMock);
        this.carts = new CartsSteps(apiClient, wireMock);
        this.auth = new AuthSteps(apiClient, wireMock);
        this.users = new UsersSteps(apiClient, wireMock);
        this.live = new LiveApiSteps(apiClient);
    }

    public static StepsFacade forMock(FakeStoreApiClient apiClient, WireMockExtension wireMock) {
        return new StepsFacade(apiClient, wireMock);
    }

    public static LiveApiSteps forLive(FakeStoreApiClient apiClient) {
        return new LiveApiSteps(apiClient);
    }
}