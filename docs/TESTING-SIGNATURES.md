# Проверка компонента сигнатур

## Быстрая автоматическая проверка (Maven)

```powershell
cd c:\Users\kkayu\OneDrive\Desktop\g\primitelaby
mvn test
```

Интеграционный тест `MalwareSignatureOperationsIntegrationTest` проверяет:

| Требование | Как проверяется |
|------------|-----------------|
| 8 операций | create, full, increment, list, update, delete, history, audit |
| Пересчёт подписи | `digitalSignatureBase64` после update ≠ после create |
| Логическое delete | запись остаётся в БД со статусом `DELETED` |
| History на update/delete | счётчик записей в `signatures_history` |
| Audit на create/update/delete | счётчик записей в `signatures_audit` |
| Полная выгрузка без DELETED | GET `/signatures` |
| Инкремент с DELETED | GET `/signatures/increment?since=...` |
| history/audit по signatureId | GET `.../history`, `.../audit` |

Нужен `keytool` (JDK) в PATH.

## Ручная проверка через Postman

### Подготовка

1. PostgreSQL на порту **5433**, БД `antivirus` (см. `.env`).
2. Keystore для ЭЦП:
   ```powershell
   .\scripts\generate-signing-keystore.ps1
   ```
3. Запуск сервера:
   ```powershell
   mvn spring-boot:run
   ```
4. Postman: **Settings → General → SSL certificate verification → OFF** (для `https://localhost:8085`).

### Импорт

- Environment: `postman/environments/local.postman_environment.json`
- Collection: `postman/collections/signatures-verification.postman_collection.json`

### Порядок

1. Папка **0. Auth** — register (если пользователей ещё нет) → login admin → login user.
2. Папка **1. Signatures** — запросы **по порядку** (у каждого есть Tests).

Переменные окружения заполняются автоматически: `adminToken`, `userToken`, `signatureId`, `since`.
