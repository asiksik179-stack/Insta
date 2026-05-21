# Insta — регистрация и авторизация (Java + API)

Веб-приложение на **Spring Boot** с REST API, подтверждением email через **Gmail** и интерфейсом в стиле **Instagram**.

## Возможности

- Регистрация (username, email, пароль)
- 6-значный код подтверждения на почту
- Вход по email или username
- JWT-токен после подтверждения / входа
- Страницы: вход, регистрация, подтверждение кода, главная

## Требования

- Java 11+ (у вас уже установлена Java 11)
- Maven **не нужен** — в проекте есть `mvnw.cmd`

## Быстрый старт (без Gmail)

Код выводится в **консоль сервера** (режим по умолчанию).

**Windows — рекомендуется PowerShell:**

```powershell
cd "C:\Users\77071\Desktop\Универ\Insta"
.\start.ps1
```

Если PowerShell блокирует скрипт:
```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
.\start.ps1
```

**Альтернатива:** двойной клик по **`run.bat`** или:
```powershell
.\mvnw.cmd spring-boot:run
```

> Если `java -version` ничего не выводит — в PATH сломанный Oracle Java.  
> Используйте **`start.ps1`** или **`run.bat`** — они запускают правильную Java автоматически.

Откройте: http://localhost:8081/login.html

> Порт **8080** занят Apache на вашем ПК — Insta работает на **8081**.

## Настройка Gmail (письма на почту)

Подробная инструкция: **[GMAIL.md](GMAIL.md)**

Кратко:

1. Включите **2FA** в Google: https://myaccount.google.com/security  
2. Создайте **пароль приложения**: https://myaccount.google.com/apppasswords  
3. Запустите **`setup-gmail.bat`** или создайте файл `application-local.properties`:

```properties
spring.mail.password=ваш_16_символьный_пароль
```

4. Перезапустите сервер (`run.bat`).

Письма отправляются с **asiksik179@gmail.com** на email, указанный при регистрации.

## API

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/auth/register` | Регистрация |
| POST | `/api/auth/verify` | Подтверждение кода |
| POST | `/api/auth/resend-code` | Повторная отправка кода |
| POST | `/api/auth/login` | Вход |
| GET | `/api/auth/me` | Текущий пользователь (Header: `Authorization: Bearer <token>`) |

### Примеры запросов

**Регистрация**
```json
POST /api/auth/register
{
  "username": "ivan_petrov",
  "email": "ivan@gmail.com",
  "password": "secret123"
}
```

**Подтверждение**
```json
POST /api/auth/verify
{
  "email": "ivan@gmail.com",
  "code": "123456"
}
```

**Вход**
```json
POST /api/auth/login
{
  "login": "ivan_petrov",
  "password": "secret123"
}
```

## Структура проекта

```
src/main/java/com/insta/
  ├── controller/   — REST API
  ├── service/      — бизнес-логика и почта
  ├── security/     — JWT
  └── entity/       — пользователь (H2)
src/main/resources/static/
  ├── login.html, register.html, verify.html, home.html
  └── css/, js/
```

## Запуск

```powershell
cd Insta
.\mvnw.cmd spring-boot:run
```

Если команда `mvn` не найдена — используйте **`mvnw.cmd`**, не `mvn`.

База H2 сохраняется в папке `data/`.
