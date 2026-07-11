# OrbitaMarket API Tests

Автотесты для проверки API платформы OrbitaMarket. Используют Java 17, RestAssured, JUnit 5 и Allure для отчетов.

## Требования
- Java 17+
- Docker (сервисы OrbitaMarket должны быть запущены)
- Gradle 8+

## Быстрый старт

```bash
# Клонировать репозиторий
git clone https://github.com/adevvvv/orbita-market-tests.git
cd orbita-market-tests

# Запустить тесты
.\gradlew clean test

# Сгенерировать Allure отчет
.\gradlew allureReport

# Открыть Allure отчет в браузере
.\gradlew allureServe
```

## Тестовые сценарии

### Payments Service (6 тестов)
| Тест | Описание |
|------|----------|
| testCreateAccount | Создание счета (201) |
| testCreateDuplicateAccount | Дубликат (409) |
| testTopUpBalance | Пополнение на 1000 |
| testGetBalance | Просмотр баланса |
| testInvalidAmount | Ошибка INVALID_AMOUNT |
| testAccountNotFound | Ошибка ACCOUNT_NOT_FOUND |

### Orders Service (7 тестов)
| Тест | Описание |
|------|----------|
| testCreateArchiveOrder | ARCHIVE заказ |
| testCreateTaskingOrder | TASKING заказ |
| testCreateMonitoringOrder | MONITORING заказ |
| testGetOrders | Список заказов |
| testGetOrderById | Заказ по ID |
| testInvalidPrice | Ошибка INVALID_PRICE |
| testOrderNotFound | Ошибка ORDER_NOT_FOUND |

### Сквозные сценарии (2 теста)
| Тест | Описание |
|------|----------|
| testHappyPath | Счет → пополнение → заказ |
| testInsufficientBalance | Недостаточно средств |

## Allure отчет

![Allure Report](docs/allure-report.png)