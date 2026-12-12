# Fake Store API — автотесты

API-автотесты для [Fake Store API](https://fakestoreapi.com): **Java 17**, **JUnit 5**, **REST Assured**, **WireMock**, **Allure**, **Maven**.

## Запуск

```bash
mvn test              # mock-тесты (WireMock), профиль по умолчанию
mvn test -Plive       # дымовые тесты на реальном API
mvn allure:serve      # отчёт Allure
```

Для live-прогона: `-Dfakestore.baseUrl=https://fakestoreapi.com`.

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

## Тестовый дизайн

Сценарии сжаты без потери проверок:

| Приём | Где применён |
|--------|----------------|
| **Классы эквивалентности** | Успешное чтение vs ошибки; валидный/невалидный логин |
| **Граничные значения** | `GET /products/{id}` для ID 999 и 1000 (404) |
| **CRUD / жизненный цикл** | Товары: POST → PUT → PATCH → DELETE |
| **Парное / табличное покрытие** | `@ParameterizedTest` для сценариев входа из `login-scenarios.json` |
| **Дымовое тестирование** | Один happy-path на реальном API |

**8 тестовых методов** (9 запусков с параметризацией auth) вместо 19 отдельных кейсов.

## Чек-лист покрытия

### Mock (WireMock)

**Products**
- [ ] `GET /products` — список, JSON, WireMock verify
- [ ] `GET /products/{id}` — десериализация модели
- [ ] `GET /products/categories` — статический mapping + ожидаемые категории
- [ ] `GET /products?limit&sort` — query-параметры уходят в запрос
- [ ] `POST /products` — тело запроса и ответ
- [ ] `PUT /products/{id}` / `PATCH /products/{id}` — обновление
- [ ] `DELETE /products/{id}` — удаление
- [ ] `GET /products/{id}` — 404 для несуществующих ID
- [ ] `GET /products/category/{category}` — 500 и задержка ответа

**Carts**
- [ ] `GET /carts` — список корзин
- [ ] `GET /carts/user/{userId}` — фильтр по пользователю
- [ ] `POST /carts` — создание с массивом позиций
- [ ] `DELETE /carts/{id}` — удаление

**Auth & Users**
- [ ] `POST /auth/login` — 200 + JWT при верных данных
- [ ] `POST /auth/login` — 401 при неверном пароле
- [ ] `GET /users/{id}` — вложенные Name, Address, Geolocation
- [ ] `POST /users` — создание, проверка тела в WireMock

### Live (smoke)

- [ ] `GET /products` — непустой ответ, обязательные поля
- [ ] `GET /products/categories` — не менее 4 категорий

## Тестовые данные

Параметры подставляются из JSON через `@TestData("testdata/...")` (`TestDataExtension`).

## Отчётность

Шаги сценариев и HTTP-трафик — в Allure (`target/allure-results`).