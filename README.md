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
2. `POST /licenses/create` — `productName`, `licenseType`, `deviceCount` (без владельца, пользователя и срока).
3. `POST /licenses/activate` — `licenseCode`, `userId`, `deviceId`, `expirationDate` (при первой активации задаются владелец, пользователь и срок).

Если `create` возвращает 409 «Ошибка целостности данных», выполните `scripts/migrate-license-create-fields.sql` в pgAdmin.
4. `GET /licenses/check` — те же `licenseCode`, `userId`, `deviceId`.
5. `POST /licenses/extend` — `licenseCode`, `additionalDays`.
6. `POST /licenses/ticket` — `deviceId`, `userId`, `licenseCode` (опционально) → `Ticket` + ЭЦП (`signature`).

Справочники `product` и `license_type` создаются при старте (`LicenseDataLoader`).

Если `POST /licenses/ticket` возвращает `{"error":"Ошибка целостности данных"}` (409), в БД устарело CHECK-ограничение на `license_history.status` без значения `TICKET_ISSUED`. Выполните в pgAdmin (от `postgres` или владельца БД):

```sql
-- см. scripts/migrate-license-history-ticket-issued.sql
```

### Ticket и модуль ЭЦП

- `Ticket` — поля по заданию; подписывается **канонический JSON (RFC 8785)** → UTF-8 → `SHA256withRSA` → Base64.
- `TicketResponse` — `ticket`, `signature`, `signatureAlgorithm`.
- Публичный сертификат для клиента: `GET /signature/public-certificate` (без JWT).
- Ключи: отдельное хранилище `signing.jks` (не `keystore.p12` для TLS).

**Создать signing.jks (один раз):**

```powershell
.\scripts\generate-signing-keystore.ps1
```

**GitHub Secrets (CI):**

| Secret | Описание |
|--------|----------|
| `SIGNING_KEYSTORE_BASE64` | `certutil -encode signing.jks` (Windows) или `base64 -w0 signing.jks` |
| `SIGNING_KEYSTORE_PASSWORD` | пароль хранилища |
| `SIGNING_PUBLIC_CERT_PEM` | опционально: `.\scripts\export-signing-public-cert.ps1` → содержимое PEM |

**Компоненты** (`com.antivirus.lab.signature`): `SignatureKeyStoreService` (Key Provider), `JsonCanonicalizer` (RFC 8785), `SigningService` (подпись), `SignatureProperties` (`signature.*` в `application.properties`).

Время жизни тикета: `ticket.lifetime-seconds` (по умолчанию 86400).

## Задание 1 (лабораторная)

1. Отдельный Git-репозиторий для серверной части.
2. Перенесены: JWT, роли, HTTPS, PostgreSQL.
3. Секреты — `.env` / GitHub Secrets (см. `.env.example`).
4. Pipeline — `.github/workflows/ci.yml`.
