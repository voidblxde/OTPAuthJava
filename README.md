# OTP Auth Service

Сервис генерации и проверки OTP-кодов.

Структура:

```
javaSIRN/
  server/   Java, API, PostgreSQL
  client/   React
  tools/    SMPPsim для SMS
```

Gradle запускать из `server/`.

## Требования

- Java 17+
- PostgreSQL
- Node.js (для фронта)

## База данных

```powershell
psql -U postgres -c "CREATE DATABASE otp_db;"
psql -U postgres -d otp_db -f server/src/main/resources/db/schema.sql
```

Пароль БД, JWT, SMTP и Telegram — в `server/src/main/resources/application.properties` (образец: `application.properties.example`).

## Запуск

Терминал 1, backend:

```powershell
cd server
.\gradlew.bat run
```

Терминал 2, frontend:

```powershell
cd client
npm install
npm run dev
```

- API: http://localhost:8080
- UI: http://localhost:5173

## API

| Метод | Путь | Доступ |
|-------|------|--------|
| POST | /api/auth/register | без токена |
| POST | /api/auth/login | без токена |
| POST | /api/otp/generate | USER, ADMIN |
| POST | /api/otp/validate | USER, ADMIN |
| PUT | /api/admin/config | ADMIN |
| GET | /api/admin/users | ADMIN |
| DELETE | /api/admin/users/{id} | ADMIN |

## Каналы OTP

**FILE** — код пишется в `server/otp_codes.log`.

**EMAIL** — SMTP в `application.properties` (smtp.host, smtp.username, smtp.password, smtp.from). Нужен пароль приложения почты.

**SMS** — SMPP через SMPPsim:

```powershell
tools\start-smppsim.bat
```

Настройки в `server/src/main/resources/sms.properties`. Код SMS смотреть в `tools/smsc-smpp-simulator-main/smppsim0.log.0`, строка `short_message=`.

**TELEGRAM** — токен бота в `application.properties`, в получателе chat_id.

## Логи

`server/logs/app.log` — запросы к API и работа сервиса.

## Сборка

```powershell
cd server
.\gradlew.bat build

cd ..\client
npm run build
```
