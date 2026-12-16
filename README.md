# Fake Store API — автотесты

API-автотесты для [Fake Store API](https://fakestoreapi.com): **Java 17**, **JUnit 5**, **REST Assured**, **WireMock**, **Allure**, **Maven**.

## Запуск

```bash
mvn test              # mock-тесты (WireMock), профиль по умолчанию
mvn test -Plive       # дымовые тесты на реальном API
mvn allure:serve      # отчёт Allure
```

Для live-прогона: `-Dfakestore.baseUrl=https://fakestoreapi.com`.

Тот же mock-профиль в контейнере (рабочая директория — корень проекта: WireMock читает `src/test/resources`):

```bash
docker build -t fakestore-api-tests .
docker run --rm fakestore-api-tests
docker run --rm fakestore-api-tests test -Plive
```

GitHub Actions запускает mock-тесты в этом образе на `push` и на `pull_request` из форка. Результаты Allure сохраняются артефактом `allure-results`.

## Структура

```
src/test/java/com/fakestore/
  base/           BaseWireMockTest, BaseLiveTest
  client/         HTTP-клиент
  steps/          вызовы API и проверки (@Step)
  helpers/        проверки ответов и WireMock
  stubs/          заглушки (classpath и __files)
  data/           @TestDataDirectory, TestConfig, expectations
  models/         Product, Cart, User, Login*
  tests/mock/     тесты на моках
  tests/live/     smoke на проде

src/test/resources/
  testdata/config/   ID, HTTP-коды, сообщения, пути к stub-файлам
  testdata/cases/    JSON по имени тестового метода
  testdata/stubs/    тела ответов для TestDataReader
  testdata/auth/     сценарии логина
  __files/           body files WireMock
  mappings/          статические mappings (GET /products/categories)
```

## Как устроены тесты

Каждый тест — вызовы `products`, `carts`, `auth` или `users`. Параметры метода приходят из `testdata/cases/` (файл = имя метода) и передаются в шаги. Текст шага задаёт `@Step`. Ответ тест не хранит.

HTTP-запросы и ответы пишутся в **консоль** (`RequestLoggingFilter` / `ResponseLoggingFilter` в `FakeStoreApiClient`) и дублируются в Allure.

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
- [ ] `POST /auth/login` — 401 при неверном пароле и при пустом пароле
- [ ] `GET /users/{id}` — вложенные Name, Address, Geolocation
- [ ] `POST /users` — создание, проверка тела в WireMock

### Live (smoke)

- [ ] `GET /products` — непустой ответ, обязательные поля
- [ ] `GET /products/categories` — минимум категорий из конфига

## Тестовые данные

- `@TestDataDirectory("testdata/cases/products")` на **тестовом методе**. Имя файла = имя метода (`shouldCreateProduct.json`). Атрибут `file` переопределяет имя.
- Один параметр — весь JSON. Несколько параметров — поля объекта по **именам параметров** (`requestBody`, `expected`, `updateBody`, …). Для имён нужен `-parameters` в компиляторе.
- `TestConfig.get()` — общие константы из `testdata/config/test-config.json`

## Отчётность

Шаги сценариев и HTTP-трафик — в Allure (`target/allure-results`).