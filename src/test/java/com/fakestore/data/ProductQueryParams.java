package com.fakestore.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductQueryParams {

    private int limit;
    private String sort;

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public Map<String, Object> asMap() {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("limit", limit);
        params.put("sort", sort);
        return params;
    }
}