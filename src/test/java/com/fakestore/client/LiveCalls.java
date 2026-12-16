package com.fakestore.client;

import io.restassured.response.Response;

import java.util.function.Supplier;

/**
 * Повтор GET к живому API, если соединение оборвалось или сервер ответил 5xx.
 * Успешный статус и 4xx возвращаются сразу: это результат сценария, а не сбой сети.
 */
public final class LiveCalls {

    private static final int ATTEMPTS = 2;

    private LiveCalls() {
    }

    public static Response get(Supplier<Response> call) {
        RuntimeException lastError = null;
        Response lastResponse = null;
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            try {
                lastResponse = call.get();
                if (lastResponse.statusCode() < 500) {
                    return lastResponse;
                }
            } catch (RuntimeException ex) {
                lastError = ex;
            }
        }
        if (lastResponse != null) {
            return lastResponse;
        }
        throw lastError;
    }
}
