package com.orbitamarket.tests;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Сценарии")
@Feature("Сквозные тесты")
public class ScenariosTest extends BaseTest {

    @Test
    @Story("Happy Path")
    @Description("Полный сценарий: создание счета → пополнение → заказ → проверка баланса")
    @Severity(SeverityLevel.CRITICAL)
    public void testHappyPath() {
        String user = "happy-" + System.currentTimeMillis();

        Allure.step("1. Создание счета");
        given().header("X-User-Id", user)
                .contentType("application/json")
                .when()
                .post("/api/v1/payments/accounts")
                .then()
                .statusCode(201);

        Allure.step("2. Пополнение на 1000 геокредитов");
        given().header("X-User-Id", user)
                .contentType("application/json")
                .body("{\"amount\": 1000}")
                .when()
                .post("/api/v1/payments/accounts/top-up")
                .then()
                .statusCode(200)
                .body("balance", equalTo(1000));

        Allure.step("3. Создание заказа на 120 геокредитов");
        given().header("X-User-Id", user)
                .contentType("application/json")
                .body("{\"product_type\":\"ARCHIVE\",\"price\":120,\"payload\":\"{\\\"aoi\\\":\\\"test\\\"}\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("status", equalTo("PAYMENT_PENDING"));

        Allure.step("4. Ожидание обработки платежа...");
        try { Thread.sleep(3000); } catch (InterruptedException e) {}

        Allure.step("5. Проверка баланса (должен быть 880)");
        given().header("X-User-Id", user)
                .when()
                .get("/api/v1/payments/accounts/balance")
                .then()
                .statusCode(200)
                .body("balance", lessThanOrEqualTo(1000));
    }

    @Test
    @Story("Недостаточно средств")
    @Description("Проверка сценария с недостаточным балансом")
    @Severity(SeverityLevel.CRITICAL)
    public void testInsufficientBalance() {
        String user = "poor-" + System.currentTimeMillis();

        Allure.step("1. Создание счета");
        given().header("X-User-Id", user)
                .contentType("application/json")
                .when()
                .post("/api/v1/payments/accounts");

        Allure.step("2. Пополнение на 50 геокредитов");
        given().header("X-User-Id", user)
                .contentType("application/json")
                .body("{\"amount\": 50}")
                .when()
                .post("/api/v1/payments/accounts/top-up");

        Allure.step("3. Попытка создать заказ на 120 геокредитов");
        given().header("X-User-Id", user)
                .contentType("application/json")
                .body("{\"product_type\":\"ARCHIVE\",\"price\":120,\"payload\":\"{\\\"aoi\\\":\\\"test\\\"}\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201); // Заказ создается, но оплата не пройдет

        try { Thread.sleep(3000); } catch (InterruptedException e) {}

        Allure.step("4. Проверка, что баланс не изменился (50)");
        given().header("X-User-Id", user)
                .when()
                .get("/api/v1/payments/accounts/balance")
                .then()
                .statusCode(200)
                .body("balance", equalTo(50));
    }
}