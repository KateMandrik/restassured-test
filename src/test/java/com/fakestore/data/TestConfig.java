package com.fakestore.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TestConfig {

    private static final String RESOURCE = "testdata/config/test-config.json";
    private static final TestConfig INSTANCE = TestDataReader.read(RESOURCE, TestConfig.class);

    private HttpStatus httpStatus;
    private Messages messages;
    private WiremockBodyFiles wiremockBodyFiles;
    private StubResources stubResources;
    private Ids ids;
    private Products products;
    private Live live;

    public static TestConfig get() {
        return INSTANCE;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public Messages getMessages() {
        return messages;
    }

    public WiremockBodyFiles getWiremockBodyFiles() {
        return wiremockBodyFiles;
    }

    public StubResources getStubResources() {
        return stubResources;
    }

    public Ids getIds() {
        return ids;
    }

    public Products getProducts() {
        return products;
    }

    public Live getLive() {
        return live;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HttpStatus {
        private int ok;
        private int notFound;
        private int unauthorized;
        private int serverError;

        public int getOk() {
            return ok;
        }

        public int getNotFound() {
            return notFound;
        }

        public int getUnauthorized() {
            return unauthorized;
        }

        public int getServerError() {
            return serverError;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Messages {
        private String productNotFound;
        private String loginFailed;
        private String internalError;

        public String getProductNotFound() {
            return productNotFound;
        }

        public String getLoginFailed() {
            return loginFailed;
        }

        public String getInternalError() {
            return internalError;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WiremockBodyFiles {
        private String productsList;
        private String productById;

        public String getProductsList() {
            return productsList;
        }

        public String getProductById() {
            return productById;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StubResources {
        private String cartsAll;
        private String cartsByUser;
        private String cartsCreateResponse;
        private String cartsDelete;
        private String productsFiltered;
        private String productUpdate;
        private String productPatch;
        private String productDelete;
        private String productCreateResponse;
        private String usersById;
        private String usersCreateResponse;
        private String errorBrokenCategory;
        private String authUnauthorizedBody;

        public String getCartsAll() {
            return cartsAll;
        }

        public String getCartsByUser() {
            return cartsByUser;
        }

        public String getCartsCreateResponse() {
            return cartsCreateResponse;
        }

        public String getCartsDelete() {
            return cartsDelete;
        }

        public String getProductsFiltered() {
            return productsFiltered;
        }

        public String getProductUpdate() {
            return productUpdate;
        }

        public String getProductPatch() {
            return productPatch;
        }

        public String getProductDelete() {
            return productDelete;
        }

        public String getProductCreateResponse() {
            return productCreateResponse;
        }

        public String getUsersById() {
            return usersById;
        }

        public String getUsersCreateResponse() {
            return usersCreateResponse;
        }

        public String getErrorBrokenCategory() {
            return errorBrokenCategory;
        }

        public String getAuthUnauthorizedBody() {
            return authUnauthorizedBody;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ids {
        private int productExisting;
        private int productUpdate;
        private int productDelete;
        private int cartDelete;
        private int cartFilterUser;
        private int userExisting;

        public int getProductExisting() {
            return productExisting;
        }

        public int getProductUpdate() {
            return productUpdate;
        }

        public int getProductDelete() {
            return productDelete;
        }

        public int getCartDelete() {
            return cartDelete;
        }

        public int getCartFilterUser() {
            return cartFilterUser;
        }

        public int getUserExisting() {
            return userExisting;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Products {
        private List<Integer> missingIds;
        private String errorCategory;
        private int minErrorDelayMs;

        public List<Integer> getMissingIds() {
            return missingIds;
        }

        public String getErrorCategory() {
            return errorCategory;
        }

        public int getMinErrorDelayMs() {
            return minErrorDelayMs;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Live {
        private int minCategoriesCount;

        public int getMinCategoriesCount() {
            return minCategoriesCount;
        }
    }
}