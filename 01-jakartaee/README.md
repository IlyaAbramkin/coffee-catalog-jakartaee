# №1. Jakarta EE

В каталоге есть отдельные списки обжарщиков и сортов кофе. В каждом можно добавлять, редактировать и удалять записи. Сервлет принимает данные из JSP-формы, а EJB сохраняет их через JPA. Перед удалением обжарщика нужно перенести или удалить его сорта.

Нужна база PostgreSQL `coffee_catalog` с владельцем `coffee_app`. Для пустой базы задать `PGCLIENTENCODING` со значением `UTF8` и запустить `psql -h localhost -U coffee_app -d coffee_catalog -f db/init.sql`.

Положить [JDBC-драйвер PostgreSQL](https://jdbc.postgresql.org/download/) в `glassfish/domains/domain1/lib` и запустить домен командой `asadmin start-domain domain1`. Если домен уже работает, перезапустить его.

В [консоли GlassFish](http://localhost:4848) создать пул `CoffeeCatalogPool` типа `javax.sql.DataSource` с классом `org.postgresql.ds.PGSimpleDataSource`.

- `serverName` и `portNumber` - `localhost` и `5432`.
- `databaseName` - `coffee_catalog`.
- `user` и `password` - `coffee_app` и пароль этой роли.

Нажать Ping в настройках пула. В JDBC Resources добавить `jdbc/CoffeeCatalog` и выбрать этот пул.

Выполнить `mvn clean package`. Через Applications / Deploy загрузить `target/coffee-catalog.war` с контекстом `coffee-catalog`. Открыть [каталог](http://localhost:8080/coffee-catalog/).

![Список сортов кофе в каталоге Jakarta EE](screenshots/catalog.png)
