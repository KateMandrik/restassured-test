package com.fakestore.base;

import com.fakestore.data.TestDataExtension;
import com.fakestore.steps.AuthSteps;
import com.fakestore.steps.CartsSteps;
import com.fakestore.steps.ProductsSteps;
import com.fakestore.steps.UsersSteps;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@ExtendWith(TestDataExtension.class)
public abstract class BaseWireMockTest extends BaseApiTest {

    @RegisterExtension
    protected static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig()
                    .dynamicPort()
                    .usingFilesUnderDirectory("src/test/resources"))
            .build();

    protected ProductsSteps products;
    protected CartsSteps carts;
    protected AuthSteps auth;
    protected UsersSteps users;

    @Override
    protected String baseUrl() {
        return wireMock.baseUrl();
    }

    @Override
    protected void onClientReady() {
        products = new ProductsSteps(apiClient, wireMock, config);
        carts = new CartsSteps(apiClient, wireMock, config);
        auth = new AuthSteps(apiClient, wireMock, config);
        users = new UsersSteps(apiClient, wireMock, config);
    }
}
