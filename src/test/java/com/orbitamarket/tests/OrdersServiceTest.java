package com.orbitamarket.tests;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Orders Service")
@Feature("Управление заказами")
public class OrdersServiceTest extends BaseTest {

    private static String testUserId;
    private static String orderId;

    @BeforeAll
    public static void init() {
        testUserId = "orders-test-" + System.currentTimeMillis();

        // Создаем счет и пополняем
        given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .when()
                .post("/api/v1/payments/accounts");

        given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .body("{\"amount\": 5000}")
                .when()
                .post("/api/v1/payments/accounts/top-up");
    }

    @Test
    @Story("Создание ARCHIVE заказа")
    @Description("Проверка создания архивного заказа")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateArchiveOrder() {
        String response = given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .body("{\"product_type\":\"ARCHIVE\",\"price\":120,\"payload\":\"{\\\"aoi\\\":\\\"POLYGON((...))\\\",\\\"capture_date\\\":\\\"2024-06-15\\\"}\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("status", equalTo("PAYMENT_PENDING"))
                .body("productType", equalTo("ARCHIVE"))
                .body("price", equalTo(120))
                .extract().path("orderId");

        orderId = response;
        Allure.step("ARCHIVE заказ создан, ID: " + orderId);
    }

    @Test
    @Story("Создание TASKING заказа")
    @Description("Проверка создания заказа на будущую съемку")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateTaskingOrder() {
        given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .body("{\"product_type\":\"TASKING\",\"price\":200,\"payload\":\"{\\\"aoi\\\":\\\"POLYGON((...))\\\"}\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("productType", equalTo("TASKING"));

        Allure.step("TASKING заказ создан");
    }

    @Test
    @Story("Создание MONITORING заказа")
    @Description("Проверка создания заказа на мониторинг")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateMonitoringOrder() {
        given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .body("{\"product_type\":\"MONITORING\",\"price\":500,\"payload\":\"{\\\"aoi\\\":\\\"POLYGON((...))\\\",\\\"cadence\\\":\\\"DAILY\\\",\\\"duration_days\\\":30}\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201)
                .body("productType", equalTo("MONITORING"));

        Allure.step("MONITORING заказ создан");
    }

    @Test
    @Story("Список заказов")
    @Description("Проверка получения списка заказов пользователя")
    @Severity(SeverityLevel.NORMAL)
    public void testGetOrders() {
        given().header("X-User-Id", testUserId)
                .when()
                .get("/api/v1/orders")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));

        Allure.step("Список заказов получен");
    }

    @Test
    @Story("Заказ по ID")
    @Description("Проверка получения заказа по идентификатору")
    @Severity(SeverityLevel.NORMAL)
    public void testGetOrderById() {
        // Создаем заказ для получения ID
        String id = given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .body("{\"product_type\":\"ARCHIVE\",\"price\":100,\"payload\":\"{\\\"test\\\":\\\"id\\\"}\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .extract().path("orderId");

        given().header("X-User-Id", testUserId)
                .when()
                .get("/api/v1/orders/" + id)
                .then()
                .statusCode(200)
                .body("orderId", equalTo(id));

        Allure.step("Заказ найден по ID: " + id);
    }

    @Test
    @Story("Ошибка INVALID_PRICE")
    @Description("Проверка ошибки при нулевой цене заказа")
    @Severity(SeverityLevel.NORMAL)
    public void testInvalidPrice() {
        given().header("X-User-Id", testUserId)
                .contentType("application/json")
                .body("{\"product_type\":\"ARCHIVE\",\"price\":0,\"payload\":\"test\"}")
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(400)
                .body("errorCode", equalTo("INVALID_PRICE"));

        Allure.step("Ошибка INVALID_PRICE возвращается корректно");
    }

    @Test
    @Story("Ошибка ORDER_NOT_FOUND")
    @Description("Проверка ошибки при запросе несуществующего заказа")
    @Severity(SeverityLevel.NORMAL)
    public void testOrderNotFound() {
        given().header("X-User-Id", testUserId)
                .when()
                .get("/api/v1/orders/00000000-0000-0000-0000-000000000000")
                .then()
                .statusCode(404)
                .body("errorCode", equalTo("ORDER_NOT_FOUND"));

        Allure.step("Ошибка ORDER_NOT_FOUND возвращается корректно");
    }
}