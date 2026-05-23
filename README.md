# Antivirus Lab Server

Серверная часть лабораторной работы «Антивирус»: перенос из проекта RBPO/Task Management.

## Возможности

- **Аутентификация**: JWT access + refresh, сессии в БД (`/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`)
- **Авторизация**: роли `ROLE_USER`, `ROLE_ADMIN`; `/users/**` только для ADMIN
- **Лицензии**: создание, активация, проверка, продление (`/licenses/**`, JWT)
- **Шифрование**: HTTPS (TLS) через `keystore.p12`
- **БД**: PostgreSQL
- **CI**: GitHub Actions — compile, test, package, артефакт JAR

## Требования

- **JDK 17+** (в `pom.xml` по умолчанию **17** — проверено локально; для JDK 22 укажите `java.version=22` и `<source>/<target>22</source>`)
- **Maven 3.6+** (или `./mvnw`)
- **PostgreSQL** (порт по умолчанию в URL — `5433`, см. `application.properties`)

## Переменные окружения

Скопируйте `.env.example` в `.env` и задайте секреты. Файл `.env` не коммитится.

| Переменная | Описание |
|------------|----------|
| `DB_NAME` | Имя БД (по умолчанию `antivirus`) |
| `DB_USERNAME` | Пользователь PostgreSQL |
| `DB_PASSWORD` | Пароль БД |
| `JWT_ACCESS_SECRET` | Секрет access-токена (≥ 32 символа) |
| `JWT_REFRESH_SECRET` | Секрет refresh-токена (≥ 32 символа) |
| `KEYSTORE_PASSWORD` | Пароль от `keystore.p12` |

Для **GitHub Actions** добавьте Secrets репозитория (как в RBPO):

- `KEYSTORE_BASE64` — base64 файла `keystore.p12`
- `KEYSTORE_PASSWORD`
- при необходимости: `DB_PASSWORD`, `JWT_ACCESS_SECRET`, `JWT_REFRESH_SECRET` (для тестов с контекстом Spring)

## PostgreSQL

```sql
CREATE DATABASE antivirus;
CREATE USER antivirus_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE antivirus TO antivirus_user;
-- PostgreSQL 15+: без этого Hibernate не создаст таблицы (permission denied for schema public)
GRANT USAGE, CREATE ON SCHEMA public TO antivirus_user;
```

Либо выполните готовый скрипт в pgAdmin (от пользователя `postgres`): `scripts/fix-postgresql-permissions.sql`.

При использовании старой БД RBPO укажите `DB_NAME=rbpo` и `DB_USERNAME=rbpo_user`.

## HTTPS keystore (не в git)

Файл `src/main/resources/keystore.p12` **не хранится в репозитории**. Создайте локально:

```bash
keytool -genkeypair -alias tomcat -keyalg RSA -keysize 2048 -storetype PKCS12 \
  -keystore src/main/resources/keystore.p12 -validity 3650 \
  -storepass YOUR_KEYSTORE_PASSWORD -keypass YOUR_KEYSTORE_PASSWORD \
  -dname "CN=localhost, OU=Dev, O=AntivirusLab, L=City, ST=State, C=RU"
```

Пароль должен совпадать с `KEYSTORE_PASSWORD` в `.env`.

Для CI: `base64 -w0 src/main/resources/keystore.p12` (Linux) и сохраните в `KEYSTORE_BASE64`.

## Запуск

### Windows (PowerShell)

```powershell
cd "c:\Users\kkayu\OneDrive\Desktop\学习\Antivirus_Lab_Server"
# загрузить .env в переменные сессии (пример)
Get-Content .env | ForEach-Object {
  if ($_ -match '^([^#=]+)=(.*)$') {
    [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
  }
}
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
set -a && source .env && set +a
./mvnw spring-boot:run
```

API: `https://localhost:8085` (Postman: отключить проверку SSL для localhost).

## Сборка и тесты

```bash
.\mvnw.cmd compile
.\mvnw.cmd test
.\mvnw.cmd package -DskipTests
```

## Структура пакетов

`com.antivirus.lab` — приложение, контроллеры, security, JPA, сервисы.

## Postman

Коллекция: `postman/collections/antivirus.postman_collection.json`.

### Лицензии (папка `licenses`)

1. `POST /auth/login` — получить Bearer token.
2. `POST /licenses/create` — `productName`: `Антивирус лаб`, `licenseType`: `ПЛАТНАЯ`, `ownerId` — id пользователя из БД.
3. `POST /licenses/activate` — `licenseCode` из ответа create, `userId`, `deviceId`.
4. `GET /licenses/check` — те же `licenseCode`, `userId`, `deviceId`.
5. `POST /licenses/extend` — `licenseCode`, `additionalDays`.
6. `POST /licenses/ticket` — `deviceId`, `userId`, `licenseCode` (опционально) → `Ticket` + ЭЦП (`signature`).

Справочники `product` и `license_type` создаются при старте (`LicenseDataLoader`).

Если `POST /licenses/ticket` возвращает `{"error":"Ошибка целостности данных"}` (409), в БД устарело CHECK-ограничение на `license_history.status` без значения `TICKET_ISSUED`. Выполните в pgAdmin (от `postgres` или владельца БД):

```sql
-- см. scripts/migrate-license-history-ticket-issued.sql
```

### Ticket и ЭЦП

- `Ticket` — дата сервера, время жизни тикета, даты лицензии, userId, deviceId, флаг блокировки.
- `TicketResponse` — `ticket` + `signature` (SHA256withRSA, ключ из `keystore.p12`).
- Время жизни тикета: `ticket.lifetime-seconds` в `application.properties` (по умолчанию 86400).

## Задание 1 (лабораторная)

1. Отдельный Git-репозиторий для серверной части.
2. Перенесены: JWT, роли, HTTPS, PostgreSQL.
3. Секреты — `.env` / GitHub Secrets (см. `.env.example`).
4. Pipeline — `.github/workflows/ci.yml`.
