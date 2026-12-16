package com.fakestore.base;

import com.fakestore.client.ApiClientFactory;
import com.fakestore.client.FakeStoreApiClient;
import com.fakestore.client.TrafficLog;
import com.fakestore.data.TestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;

/**
 * Шаблон подготовки клиента. Наследник задаёт адрес и то, что нужно после клиента.
 */
public abstract class BaseApiTest {

    protected TestConfig config;
    protected FakeStoreApiClient apiClient;
    protected final TrafficLog traffic = new TrafficLog();

    @RegisterExtension
    final FailureTrafficAttachment attachment = new FailureTrafficAttachment(traffic);

    @BeforeEach
    final void initApiClient() {
        config = TestConfig.get();
        apiClient = ApiClientFactory.create(baseUrl(), traffic);
        onClientReady();
    }

    protected abstract String baseUrl();

    protected void onClientReady() {
    }
}
