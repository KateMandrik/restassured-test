# Fake Store API — автотесты

API-автотесты для [Fake Store API](https://fakestoreapi.com): **Java 17**, **JUnit 5**, **REST Assured**, **WireMock**, **Allure**, **Maven**.

## Запуск

```bash
mvn test              # mock-тесты (WireMock), профиль по умолчанию
mvn test -Plive       # дымовые тесты на реальном API
mvn allure:serve      # отчёт Allure
```

Для live-прогона можно задать базовый URL: `-Dfakestore.baseUrl=https://fakestoreapi.com`.

## Структура

```
src/test/java/com/fakestore/
  client/      HTTP-клиент
  steps/       шаги с @Step (Allure, на русском)
  helpers/     общие проверки
  stubs/       заглушки WireMock
  data/        @TestData и загрузка JSON
  tests/mock/  тесты на моках
  tests/live/  smoke на проде

src/test/resources/testdata/   тестовые данные и ответы заглушек
```

## Тестовые данные

Параметры теста подставляются из JSON через `@TestData("testdata/...")` (см. `TestDataExtension`).

## Отчётность

Шаги сценариев и HTTP-трафик попадают в Allure (`target/allure-results`).