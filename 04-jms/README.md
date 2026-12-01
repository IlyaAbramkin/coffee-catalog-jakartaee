# №4. JMS

В базе `coffee_catalog` из [№1](../01-jakartaee/README.md) выполнить `psql -h localhost -U coffee_app -d coffee_catalog -f db/audit.sql`. Подключение остаётся через `jdbc/CoffeeCatalog`.

В [консоли GlassFish](http://localhost:4848) добавить два ресурса в JMS Resources.

- Connection Factory `jms/CoffeeCatalogConnectionFactory` типа `jakarta.jms.ConnectionFactory`.
- Destination Resource `jms/CoffeeCatalogChanges` типа `jakarta.jms.Topic` с физическим именем `CoffeeCatalogChanges`.

Один MDB пишет события в журнал, второй смотрит остаток и отправляет письмо. Topic нужен, чтобы оба получили событие.

Запустить [Mailpit](https://mailpit.axllent.org/docs/install/) командой `mailpit.exe --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025`. В Jakarta Mail Sessions добавить `mail/CoffeeCatalog`. Хост `127.0.0.1`, пользователь `coffee`, отправитель `coffee@catalog.test`, протокол `smtp`. В дополнительных параметрах указать следующие значения.

- `mail-smtp-port` - `1025`.
- `mail-smtp-auth` и `mail-smtp-starttls-enable` - `false`.
- `mail-coffee-recipient` - `alerts@catalog.test`.

Выполнить `mvn clean package`. Загрузить `target/coffee-catalog-jms.war` через Applications / Deploy с контекстом `coffee-catalog-jms`. Открыть [каталог](http://localhost:8080/coffee-catalog-jms/).

При смене остатка с 5 на 4 пачки в [Mailpit](http://127.0.0.1:8025) появится письмо. При смене с 4 на 3 добавится только запись в журнале. Журнал можно посмотреть запросом `SELECT * FROM catalog_audit ORDER BY id DESC`.
