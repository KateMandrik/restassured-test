package com.fakestore.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;

/**
 * Собирает общий spec: Allure, консольный лог и дополнительные фильтры.
 */
public final class ApiClientFactory {

    private ApiClientFactory() {
    }

    public static FakeStoreApiClient create(String baseUrl, Filter... extraFilters) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL));
        for (Filter filter : extraFilters) {
            builder.addFilter(filter);
        }
        return new FakeStoreApiClient(builder.build());
    }
}
