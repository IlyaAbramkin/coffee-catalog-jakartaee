# №3. REST

Обжарщиков и сорта можно просматривать и менять через API. Формат запроса задаёт `Content-Type`, а формат ответа задаёт `Accept`. Для обоих подходит JSON или XML.

Подключение к PostgreSQL такое же, как в первой лабораторной работе. Выполнить `mvn clean package`, загрузить `target/coffee-catalog-rest.war` через Applications / Deploy. Указать контекст `coffee-catalog-rest`.

В JAX-RS путь задаётся через `@Path`, в Spring REST через `@RequestMapping` в классе с `@RestController`. Я выбрал JAX-RS, потому что он уже есть в GlassFish и можно использовать EJB из первой лабораторной.

Списки открываются по адресам `/api/roasters` и `/api/coffee-sorts`. Для отдельной записи добавить к адресу `/{id}`. Взаимодействовать с записями можно через `PUT`, `POST`, `DELETE`. Для тела запроса передать `Content-Type`.

```text
curl.exe -H "Accept: application/json" http://localhost:8080/coffee-catalog-rest/api/roasters
curl.exe -H "Accept: application/xml" http://localhost:8080/coffee-catalog-rest/api/roasters
```

![Список сортов из XML-ответа после XSLT в Firefox](screenshots/xslt.png)
