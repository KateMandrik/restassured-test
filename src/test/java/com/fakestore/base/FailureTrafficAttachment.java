package com.fakestore.base;

import com.fakestore.client.TrafficLog;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/**
 * На падении теста прикладывает журнал HTTP к отчёту Allure.
 */
public final class FailureTrafficAttachment implements TestWatcher {

    private final TrafficLog traffic;

    public FailureTrafficAttachment(TrafficLog traffic) {
        this.traffic = traffic;
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        try {
            Allure.addAttachment("HTTP-журнал", traffic.dump());
        } catch (RuntimeException ignored) {
            // Вложение не должно подменять исходную ошибку теста.
        }
    }
}
