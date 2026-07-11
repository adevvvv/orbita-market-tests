package com.orbitamarket.tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static final String BASE_URL = "http://localhost:8080";
    protected static final String TEST_USER = "auto-test-" + System.currentTimeMillis();

    protected static RequestSpecification requestSpec;

    @BeforeAll
    public static void setUp() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());

        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("X-User-Id", TEST_USER)
                .build();
    }

    protected RequestSpecification givenUser(String userId) {
        return given()
                .spec(requestSpec)
                .header("X-User-Id", userId);
    }

    protected RequestSpecification givenTestUser() {
        return given().spec(requestSpec);
    }
}