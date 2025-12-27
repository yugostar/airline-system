# Система управления авиаперевозками

## Описание
Spring Boot приложение для управления авиаперевозками с использованием PostgreSQL.

## Основные сущности
- **Aircraft** - Самолёты (модель, вместимость)
- **Airport** - Аэропорты (код, название, город)
- **Passenger** - Пассажиры (имя, фамилия, номер паспорта)
- **Flight** - Рейсы (номер, время вылета/прилёта, статус)
- **Booking** - Бронирования (рейс, пассажир, место, статус)

## Доступные операции

### CRUD операции
- Создание, чтение, обновление, удаление для всех сущностей

### Бизнес-операции
1. **Поиск рейсов** между аэропортами
2. **Бронирование билетов** с проверкой доступности мест
3. **Отмена бронирований**
4. **Просмотр бронирований пассажира**
5. **Проверка загруженности рейса**

## Технологии
- Java 17, Spring Boot 3.5.6
- PostgreSQL 18
- Spring Data JPA
- Maven

## Безопасность API (Задание 4)
В проект подключён **Spring Security**:

- **HTTP Basic Auth** для аутентификации
- **CSRF защита** с токеном в cookie `XSRF-TOKEN` (клиент отправляет значение в заголовке `X-XSRF-TOKEN`)
- Пользователи хранятся в БД (JPA entity `AppUser`). Пароль хранится **только в виде BCrypt-хэша**.
- Добавлена **регистрация**: `POST /api/auth/register`
- При регистрации выполняется проверка надёжности пароля:
  - минимум 8 символов
  - хотя бы 1 буква
  - хотя бы 1 цифра
  - хотя бы 1 спецсимвол

### Роли и доступы
- `USER`:
  - чтение справочников и рейсов: `GET /api/aircraft/**`, `GET /api/airports/**`, `GET /api/flights/**`
  - создание пассажира: `POST /api/passengers`
  - бизнес-операции бронирования: `POST /api/bookings/book`, `PUT /api/bookings/{id}/cancel`, `GET /api/bookings/passenger/{passengerId}`
- `ADMIN`:
  - все операции (`CRUD` + бизнес-операции)

### Регистрация
`POST /api/auth/register`

Пример тела запроса:
```json
{
  "username": "user1",
  "password": "User123!"
}
```

### Получение CSRF токена
`GET /api/csrf` (доступно без авторизации) — возвращает токен и выставляет cookie `XSRF-TOKEN`.

Для **POST/PUT/DELETE** запросов (кроме регистрации) нужно передавать:
- cookie `XSRF-TOKEN`
- заголовок `X-XSRF-TOKEN: <token>`

### Создание администратора без хранения в коде/скриптах
Чтобы протестировать роль `ADMIN`, задайте переменные окружения перед запуском приложения:

```bash
export APP_ADMIN_USERNAME=admin
export APP_ADMIN_PASSWORD='Admin123!'
```

При старте приложения администратор будет создан автоматически, если такого логина ещё нет.

## API Endpoints

### Самолёты
- `GET /api/aircraft` - получить все самолёты
- `POST /api/aircraft` - создать самолёт
- `GET /api/aircraft/{id}` - получить самолёт по ID
- `PUT /api/aircraft/{id}` - обновить самолёт
- `DELETE /api/aircraft/{id}` - удалить самолёт

### Аэропорты, Пассажиры, Рейсы, Бронирования - аналогичные endpoints

### Бизнес-операции
- `GET /api/flights/search?departureId=1&arrivalId=2` - поиск рейсов
- `POST /api/bookings/book` - бронирование билета
- `PUT /api/bookings/{id}/cancel` - отмена бронирования
- `GET /api/bookings/passenger/{passengerId}` - бронирования пассажира
- `GET /api/flights/{id}/load` - загруженность рейса

## HTTPS / TLS (Задание 6)

В репозитории **нет** приватных ключей и keystore — они генерируются локально и лежат в `certs/out/` (эта папка в `.gitignore`).

### 1) Сгенерировать цепочку сертификатов (минимум 3 звена)
Требование задания: **в каждом сертификате есть номер студенческого билета** — он записывается в поле `serialNumber` Subject.

**Windows (CMD):**
```bat
set STUDENT_ID=ВАШ_НОМЕР_СТУДЕНЧЕСКОГО
certs\scripts\generate-chain.cmd
```

**macOS/Linux/Git-Bash:**
```bash
export STUDENT_ID=ВАШ_НОМЕР_СТУДЕНЧЕСКОГО
./certs/scripts/generate-chain.sh
```

Результат:
- `certs/out/rs-airline-keystore.p12` — keystore (PKCS12) для Spring Boot
- `certs/out/rs-root-ca-trust.pem` — корневой сертификат (для добавления в доверенные)

### 2) Включить HTTPS в Spring Boot
Запускайте приложение с переменными окружения:

```text
SSL_ENABLED=true
SERVER_PORT=8443
SSL_KEYSTORE_PATH=<абсолютный_путь_до_...\certs\out\rs-airline-keystore.p12>
SSL_KEYSTORE_PASSWORD=changeit
```

После этого сервис будет доступен по:
- `https://localhost:8443/...`

### 3) Добавить сертификат в доверенные (Windows)
Импортируй `certs/out/rs-root-ca-trust.pem` в доверенные корневые:

```bat
certutil -addstore -f "Root" certs\out\rs-root-ca-trust.pem
```

(После импорта браузер перестанет ругаться на сертификат.)

### 4) CI (GitHub Actions / GitLab CI)
В проект добавлены пайплайны, которые делают:
- компиляция
- тесты
- упаковка
- загрузка артефакта (jar)

Чтобы **не хранить keystore и пароль** в репозитории, в CI предусмотрены секреты/variables:
- `TLS_KEYSTORE_B64` — содержимое `rs-airline-keystore.p12`, закодированное в Base64
- `TLS_KEYSTORE_PASSWORD` — пароль keystore

Пайплайн декодирует keystore во время сборки (в рантайме runner-а) и не коммитит его в git.
