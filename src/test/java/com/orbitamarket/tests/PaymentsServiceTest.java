package com.orbitamarket.tests;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Epic("Payments Service")
@Feature("Управление счетами")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PaymentsServiceTest extends BaseTest {

    private static final String TEST_USER = "payments-test-" + System.currentTimeMillis();
    private static boolean accountCreated = false;

    @Test
    @Order(1)
    @Story("Создание счета")
    @Description("Проверка создания нового счета для пользователя")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateAccount() {
        Response response = given()
                .header("X-User-Id", TEST_USER)
                .contentType("application/json")
                .when()
                .post("/api/v1/payments/accounts")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .extract().response();

        if (response.statusCode() == 201 || response.statusCode() == 200) {
            accountCreated = true;
            Allure.step("Счет создан успешно");
        }
    }

    @Test
    @Order(2)
    @Story("Дубликат счета")
    @Description("Проверка идемпотентности создания счета")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateDuplicateAccount() {
        // Пытаемся создать дубликат
        given()
                .header("X-User-Id", TEST_USER)
                .contentType("application/json")
                .when()
                .post("/api/v1/payments/accounts")
                .then()
                .statusCode(409)
                .body("errorCode", equalTo("ACCOUNT_ALREADY_EXISTS"));

        Allure.step("Дубликат счета не создается (409)");
    }

    @Test
    @Order(3)
    @Story("Пополнение баланса")
    @Description("Проверка пополнения счета на 1000 геокредитов")
    @Severity(SeverityLevel.CRITICAL)
    public void testTopUpBalance() {
        // Пополняем
        given()
                .header("X-User-Id", TEST_USER)
                .contentType("application/json")
                .body("{\"amount\": 1000}")
                .when()
                .post("/api/v1/payments/accounts/top-up")
                .then()
                .statusCode(200)
                .body("balance", greaterThanOrEqualTo(1000))
                .body("currency", equalTo("geocredits"));

        Allure.step("Баланс пополнен на 1000 геокредитов");
    }

    @Test
    @Order(4)
    @Story("Просмотр баланса")
    @Description("Проверка получения текущего баланса")
    @Severity(SeverityLevel.CRITICAL)
    public void testGetBalance() {
        given()
                .header("X-User-Id", TEST_USER)
                .when()
                .get("/api/v1/payments/accounts/balance")
                .then()
                .statusCode(200)
                .body("userId", equalTo(TEST_USER))
                .body("currency", equalTo("geocredits"))
                .body("balance", greaterThanOrEqualTo(0));

        Allure.step("Баланс получен успешно");
    }

    @Test
    @Order(5)
    @Story("Ошибка INVALID_AMOUNT")
    @Description("Проверка ошибки при отрицательной сумме пополнения")
    @Severity(SeverityLevel.NORMAL)
    public void testInvalidAmount() {
        given()
                .header("X-User-Id", TEST_USER)
                .contentType("application/json")
                .body("{\"amount\": -100}")
                .when()
                .post("/api/v1/payments/accounts/top-up")
                .then()
                .statusCode(400)
                .body("errorCode", equalTo("INVALID_AMOUNT"));

        Allure.step("Ошибка INVALID_AMOUNT возвращается корректно");
    }

    @Test
    @Order(6)
    @Story("Ошибка ACCOUNT_NOT_FOUND")
    @Description("Проверка ошибки при запросе баланса несуществующего пользователя")
    @Severity(SeverityLevel.NORMAL)
    public void testAccountNotFound() {
        given()
                .header("X-User-Id", "nonexistent-user-99999")
                .when()
                .get("/api/v1/payments/accounts/balance")
                .then()
                .statusCode(404)
                .body("errorCode", equalTo("ACCOUNT_NOT_FOUND"));

        Allure.step("Ошибка ACCOUNT_NOT_FOUND возвращается корректно");
    }
}