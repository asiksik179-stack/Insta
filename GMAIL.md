# Настройка Gmail для кодов подтверждения

Письма отправляются с **asiksik179@gmail.com** на почту, которую вы указываете при регистрации.

## Шаг 1 — Двухфакторная аутентификация Google

1. Откройте: https://myaccount.google.com/security  
2. Включите **Двухэтапную аутентификацию** (обязательно для паролей приложений).

## Шаг 2 — Пароль приложения

1. Откройте: https://myaccount.google.com/apppasswords  
2. Выберите приложение: **Почта** (или «Другое» → Insta).  
3. Устройство: **Windows**.  
4. Google покажет **16-символьный пароль** (например `abcd efgh ijkl mnop`).  
5. Скопируйте его **без пробелов**: `abcdefghijklmnop`.

## Шаг 3 — Файл в проекте

В папке `Insta` создайте файл **`application-local.properties`**:

```properties
spring.mail.password=abcdefghijklmnop
```

(подставьте свой пароль приложения)

Можно скопировать шаблон:

```powershell
copy application-local.properties.example application-local.properties
```

Затем откройте `application-local.properties` и вставьте пароль.

## Шаг 4 — Перезапуск сервера

```powershell
.\mvnw.cmd spring-boot:run
```

или `run.bat`.

При регистрации в консоли должно быть:
```
[MAIL] Код отправлен на asiksik179@gmail.com
```

Проверьте папку **Входящие** и **Спам** в Gmail.

## Если письмо не приходит

- Проверьте пароль в `application-local.properties` (без пробелов и кавычек).  
- Убедитесь, что 2FA включена в Google.  
- Посмотрите в консоли `[MAIL ERROR]` — там будет причина.  
- Пока Gmail не настроен, код всё равно выводится в консоль: `[DEV] Verification code...`
