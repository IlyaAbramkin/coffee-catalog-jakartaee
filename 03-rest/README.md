# №3. REST

Обжарщиков и сорта можно просматривать и менять через API. Формат запроса задаёт `Content-Type`, а формат ответа задаёт `Accept`. Для обоих подходит JSON или XML. В XML-ответе есть ссылка на XSLT, поэтому Firefox показывает списки и карточки со ссылками между ними.

Подключение к PostgreSQL такое же, как [в №1](../01-jakartaee/README.md). Выполнить `mvn clean package`, загрузить `target/coffee-catalog-rest.war` через Applications / Deploy. Указать контекст `coffee-catalog-rest`.

В JAX-RS путь задаётся через `@Path`, в Spring REST через `@RequestMapping` в классе с `@RestController`. Я выбрал JAX-RS, потому что он уже есть в GlassFish и можно использовать EJB из №1.

Списки открываются по адресам `/api/roasters` и `/api/coffee-sorts`. Для отдельной записи добавить к адресу `/{id}`. Изменить запись можно через `PUT`, добавить через `POST`, удалить через `DELETE`. Для тела запроса передать `Content-Type` с нужным форматом.

```text
curl.exe -H "Accept: application/json" http://localhost:8080/coffee-catalog-rest/api/roasters
curl.exe -H "Accept: application/xml" http://localhost:8080/coffee-catalog-rest/api/roasters
```

Для проверки XSLT открыть [список сортов](http://localhost:8080/coffee-catalog-rest/api/coffee-sorts) в Firefox.

![Список сортов из XML-ответа после XSLT в Firefox](screenshots/xslt.png)
