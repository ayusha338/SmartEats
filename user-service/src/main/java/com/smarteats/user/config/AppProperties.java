package com.smarteats.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Pagination pagination = new Pagination();

    public Jwt getJwt() {
        return jwt;
    }

    public Pagination getPagination() {
        return pagination;
    }

    public static class Jwt {
        private String secret = "default-secret";
        private long expirationMs = 86400000;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

//    public static class Jwt {
//        private String secret;
//        private long expirationMs;
//
//        public String getSecret() {
//            return secret;
//        }
//
//        public void setSecret(String secret) {
//            this.secret = secret;
//        }
//
//        public long getExpirationMs() {
//            return expirationMs;
//        }
//
//        public void setExpirationMs(long expirationMs) {
//            this.expirationMs = expirationMs;
//        }
//    }

//    public static class Pagination {
//        private int defaultPageSize;
//        private int maxPageSize;
//
//        public int getDefaultPageSize() {
//            return defaultPageSize;
//        }
//
//        public void setDefaultPageSize(int defaultPageSize) {
//            this.defaultPageSize = defaultPageSize;
//        }
//
//        public int getMaxPageSize() {
//            return maxPageSize;
//        }
//
//        public void setMaxPageSize(int maxPageSize) {
//            this.maxPageSize = maxPageSize;
//        }
//    }

    public static class Pagination {
        private int defaultPageSize = 20;
        private int maxPageSize = 100;

        public int getDefaultPageSize() { return defaultPageSize; }
        public void setDefaultPageSize(int defaultPageSize) { this.defaultPageSize = defaultPageSize; }
        public int getMaxPageSize() { return maxPageSize; }
        public void setMaxPageSize(int maxPageSize) { this.maxPageSize = maxPageSize; }
    }
}
