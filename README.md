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
  client/         HTTP-клиент
  steps/          атомарные шаги (@Step для Allure)
  helpers/        проверки ответов и WireMock
  stubs/          заглушки (пути к JSON из конфига)
  data/           @TestDataDirectory, TestConfig, expectations
  tests/mock/     тесты на моках
  tests/live/     smoke на проде

src/test/resources/testdata/
  config/         ID, HTTP-коды, сообщения, пути к stub-файлам
  cases/          JSON по имени тестового метода
  config/         общие константы
  stubs/          ответы WireMock
```

## Как устроены тесты

Каждый тест читается как сценарий **Arrange → Act → Assert**: в методе видны отдельные вызовы `stub*` / `get*` / `assert*`, без «чёрных ящиков» на весь кейс. Константы и ожидания — в `testdata/`, не в коде шагов.

**Параметризация:** логин (`login-scenarios.json`), отсутствующие ID товаров (`test-config.json` → `products.missingIds`).

## Тестовый дизайн

| Приём | Где применён |
|--------|----------------|
| Классы эквивалентности | Успешное чтение / ошибки; валидный и невалидный логин |
| Граничные значения | 404 для ID из `missingIds` |
| CRUD | Отдельные тесты на create, update, delete |
| Табличные данные | `@ParameterizedTest` + JSON |
| Дымовые тесты | Live: products и categories |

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
- [ ] `GET /products/categories` — минимум категорий из конфига

## Тестовые данные

- `@TestDataDirectory("testdata/cases/products")` на **тестовом методе** — JSON берётся из папки; имя файла = имя метода (`shouldCreateProduct.json`). Атрибут `file` переопределяет имя файла.
- Один параметр — весь JSON десериализуется в тип параметра. Несколько параметров — JSON-объект с полями по **именам параметров** (`requestBody`, `expected`, …). Для имён нужен `-parameters` в компиляторе.
- `TestConfig.get()` — общие константы из `testdata/config/test-config.json`

## Отчётность

Шаги сценариев и HTTP-трафик — в Allure (`target/allure-results`).