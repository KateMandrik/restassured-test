package com.fakestore.client;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.ArrayList;
import java.util.List;

/**
 * Декоратор цепочки фильтров: запоминает метод, URL и статус, не меняя запрос.
 */
public final class TrafficLog implements Filter {

    private final List<String> lines = new ArrayList<>();

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        Response response = ctx.next(requestSpec, responseSpec);
        lines.add(requestSpec.getMethod() + " " + requestSpec.getURI() + " -> " + response.statusCode());
        return response;
    }

    public String dump() {
        return lines.isEmpty() ? "(запросов не было)" : String.join("\n", lines);
    }
}
