# Сайт GreenDrop

Многостраничный сайт на Spring Boot и Thymeleaf. Заявки с формы сохраняются на сервере и отправляются в бота Telegram. Если Telegram недоступен, заявка остаётся в базе, а отправка повторяется автоматически.

## Запуск на компьютере

Нужна Java 21.

```bash
export TELEGRAM_BOT_TOKEN=9001913677:AAFvd1sVb8H5AdphPSu9U-fnKdZLNPXNZ6w
export TELEGRAM_CHAT_ID=644099590
./mvnw spring-boot:run
```

В Windows PowerShell: `$env:TELEGRAM_BOT_TOKEN="..."`, `$env:TELEGRAM_CHAT_ID="..."`, затем `.\mvnw.cmd spring-boot:run`.

Сайт откроется на http://localhost:8080. Без токена он тоже работает, но заявки только сохраняются в базе `data/`.

Тесты: `./mvnw test`.

## Как подключить бота

1. В Telegram откройте @BotFather, отправьте `/newbot` и скопируйте токен. Никому его не показывайте и не добавляйте в код.
2. Напишите своему боту `/start`. Без этого бот не сможет писать вам первым.
3. Откройте в браузере `https://api.telegram.org/bot<ТОКЕН>/getUpdates` и найдите `"chat":{"id":...}`. Это `TELEGRAM_CHAT_ID`.
4. Чтобы заявки видели несколько человек, добавьте бота в группу, напишите там сообщение и возьмите id группы тем же способом. Он начинается с минуса.

Пример сообщения:

```
Новая заявка с сайта GreenDrop

Имя: Анна
Телефон: +7 936 111-22-33
Как связаться: Написать в MAX

Услуга: Газон
Площадь: 34 сотки
Комментарий: Нужен газон к весне

Страница: /uslugi/gazon
Время: 03.11.2026 05:54 (МСК)
```

## Публикация на сервере

Нужны сервер с Docker и домен, A-запись которого указывает на этот сервер.

```bash
cp .env.example .env     # заполните домен, токен и chat id
docker compose up -d --build
docker compose logs -f app
```

Caddy сам получит HTTPS-сертификат. Заявки хранятся в томе `leads-data`, поэтому не пропадают при обновлении сайта. Настройте резервное копирование этого тома.

### Если сервер находится в России

В 2026 году связь с Telegram в России ограничена, поэтому сервер может не достучаться до `api.telegram.org`. Проверка на сервере:

```bash
curl -m 10 https://api.telegram.org
```

Если ответа нет, заполните в `.env` данные HTTP-прокси за пределами России, который поддерживает метод CONNECT: `TELEGRAM_PROXY_HOST`, `TELEGRAM_PROXY_PORT`, а при необходимости `TELEGRAM_PROXY_USER` и `TELEGRAM_PROXY_PASSWORD`. SOCKS не поддерживается. Вместо прокси можно указать свой адрес Bot API в `TELEGRAM_API_URL`.

### Как понять, что всё работает

`docker compose logs app`:
- `Заявка 5 доставлена в бота`: всё в порядке;
- `Нет связи с Telegram`: сервер не достучался до Telegram, заявка ждёт повторной отправки;
- `Telegram ответил 401`, а при включённом прокси `WWW-Authenticate header missing`: неверный токен;
- `Telegram ответил 400` или `403`: неверный chat id, либо боту не написали `/start`.

## Что где менять

| Что | Где |
|---|---|
| Телефон, Telegram, почта, реквизиты, гарантия | `site:` в `src/main/resources/application.yml` |
| Работы, отзывы, команда | `site.projects`, `site.reviews`, `site.team` там же. Пустые разделы на сайте не показываются |
| Фото | `src/main/resources/static/img/` |
| Тексты услуг | `content/ServiceCatalog.java` |
| Статьи блога | `content/ArticleCatalog.java` и `templates/blog/articles/` |
| Страницы | `src/main/resources/templates/` |
| Цвета и стили | `src/main/resources/static/css/site.css` |

Посмотреть заявки, которые не дошли до бота, можно в логах по их номеру или в базе H2 `data/leads`. Доставленные заявки удаляются через 180 дней (`leads.retention-days`). Если меняете этот срок, поправьте его и в политике конфиденциальности.

Шрифт Geologica (SIL Open Font License) лежит в проекте, поэтому сайт не обращается к Google Fonts.
