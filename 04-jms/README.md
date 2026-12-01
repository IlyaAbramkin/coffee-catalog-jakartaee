# №4. JMS

В базе `coffee_catalog` из [№1](../01-jakartaee/README.md) выполнить `psql -h localhost -U coffee_app -d coffee_catalog -f db/audit.sql`. Подключение остаётся через `jdbc/CoffeeCatalog`.

В [консоли GlassFish](http://localhost:4848) добавить два ресурса в JMS Resources.

- Connection Factory `jms/CoffeeCatalogConnectionFactory` типа `jakarta.jms.ConnectionFactory`.
- Destination Resource `jms/CoffeeCatalogChanges` типа `jakarta.jms.Topic` с физическим именем `CoffeeCatalogChanges`.

При добавлении, редактировании или удалении записи каталог отправляет событие в Topic, откуда его получают оба MDB. Один записывает в `catalog_audit` операцию, тип записи, её ID и данные. Второй отправляет письмо, если было хотя бы пять пачек, а стало меньше пяти.

Запустить [Mailpit](https://mailpit.axllent.org/docs/install/) командой `mailpit.exe --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025`. В Jakarta Mail Sessions добавить `mail/CoffeeCatalog`. Хост `127.0.0.1`, пользователь `coffee`, отправитель `coffee@catalog.test`, протокол `smtp`. В дополнительных параметрах указать следующие значения.

- `mail-smtp-port` - `1025`.
- `mail-smtp-auth` и `mail-smtp-starttls-enable` - `false`.
- `mail-coffee-recipient` - `alerts@catalog.test`.

Выполнить `mvn clean package`. Загрузить `target/coffee-catalog-jms.war` через Applications / Deploy с контекстом `coffee-catalog-jms`. Открыть [каталог](http://localhost:8080/coffee-catalog-jms/).

При смене остатка с 5 на 4 пачки в [Mailpit](http://127.0.0.1:8025) появится письмо. При смене с 4 на 3 добавится только запись в журнале. Журнал можно посмотреть запросом `SELECT * FROM catalog_audit ORDER BY id DESC`.

Письмо в Mailpit после снижения остатка.

![Письмо о низком остатке кофе в Mailpit](screenshots/mailpit.png)

Записи из PostgreSQL для тестового сорта.

![Результат SQL-запроса к журналу изменений](screenshots/audit.png)
