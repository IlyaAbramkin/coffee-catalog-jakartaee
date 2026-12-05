# №1. Jakarta EE

В каталоге есть отдельные списки обжарщиков и сортов кофе. В каждом можно добавлять, редактировать и удалять записи. Сервлет принимает данные из JSP-формы, а EJB сохраняет их через JPA. Перед удалением обжарщика нужно перенести или удалить его сорта.

## Запуск в Docker Compose

Все команды выполняются из каталога `01-jakartaee`. Проверенный стенд использует JDK 21, Maven 3.9.13 для сборки, GlassFish 7.1.1, PostgreSQL 17.12 и драйвер PostgreSQL JDBC 42.7.15.

```powershell
docker compose up --build --wait --wait-timeout 120
```

Compose инициализирует пустую базу, настраивает JDBC-пул и развёртывает WAR. Открыть [каталог](http://127.0.0.1:8080/coffee-catalog/). Команда `docker compose down` останавливает стенд. Данные PostgreSQL сохраняются в именованном томе.

## Ручное развёртывание для защиты

1. В PowerShell запустить сервер и БД в режиме ручного развёртывания, затем скопировать собранный WAR из контейнера.

   ```powershell
   $env:LAB1_AUTO_DEPLOY = 'false'
   docker compose up --build --wait --wait-timeout 120
   New-Item -ItemType Directory -Force target | Out-Null
   docker compose cp app:/opt/catalog/app.war ./target/coffee-catalog.war
   ```

2. Открыть [консоль GlassFish](https://127.0.0.1:4848/) и войти как `admin`. Для локального стенда пароль по умолчанию — `coffee-admin-local`. Если задана переменная `GLASSFISH_ADMIN_PASSWORD`, использовать её значение. Консоль использует самоподписанный сертификат домена.
3. В **Resources → JDBC → JDBC Connection Pools → CoffeeCatalogPool** выполнить **Ping**. Пул должен обращаться к `postgres:5432`, а ресурс `jdbc/CoffeeCatalog` — ссылаться на него.
4. В **Applications → Deploy** выбрать **Packaged File to be Uploaded to the Server**, затем указать `target/coffee-catalog.war`. Задать **Context Root** `coffee-catalog` и нажать **OK**. После появления приложения в списке открыть [каталог](http://127.0.0.1:8080/coffee-catalog/). [Руководство GlassFish](https://glassfish.org/docs/7.1.1/quick-start-guide.html#to-deploy-the-sample-application-by-using-the-administration-console)

Для возврата к автоматическому развёртыванию установить `$env:LAB1_AUTO_DEPLOY = 'true'` и снова выполнить команду запуска Compose.

## Запуск с локальными GlassFish и PostgreSQL

Проверенная среда — JDK 21, Maven 3.9.11, GlassFish 7.1.1 Web Profile, PostgreSQL 17.12 и PostgreSQL JDBC 42.7.15. GlassFish запускается на JDK, поскольку сервер компилирует JSP.

1. Создать базу `coffee_catalog` с владельцем `coffee_app`. Для пустой базы задать `PGCLIENTENCODING=UTF8` и выполнить `psql -h localhost -U coffee_app -d coffee_catalog -v ON_ERROR_STOP=1 -f db/init.sql`.
2. Положить JDBC-драйвер PostgreSQL в `glassfish/domains/domain1/lib`, затем запустить домен командой `asadmin start-domain domain1`.
3. В консоли GlassFish создать пул `CoffeeCatalogPool` типа `javax.sql.DataSource` с классом `org.postgresql.ds.PGSimpleDataSource`. Задать `serverName=localhost`, `portNumber=5432`, `databaseName=coffee_catalog`, `user=coffee_app` и пароль роли. Выполнить **Ping**. В **JDBC Resources** добавить `jdbc/CoffeeCatalog` и выбрать этот пул.
4. Из каталога `01-jakartaee` выполнить `mvn clean package`. Через **Applications → Deploy** загрузить `target/coffee-catalog.war` с контекстом `coffee-catalog`. Открыть [каталог](http://localhost:8080/coffee-catalog/).

## Обновление существующей базы

Перед развёртыванием версии приложения с контролем изменений выполнить `psql -h localhost -U coffee_app -d coffee_catalog -v ON_ERROR_STOP=1 -f db/migrations/001-add-entity-versions.sql`. Для запущенной БД в Compose выполнить в PowerShell:

```powershell
Get-Content -Raw db/migrations/001-add-entity-versions.sql | docker compose exec -T postgres psql -U coffee_app -d coffee_catalog -v ON_ERROR_STOP=1
```

## Сквозные проверки

После запуска каталога выполнить `java tests/StaleEditTest.java` из каталога лабораторной с JDK 21. Для другого адреса передать URL каталога первым аргументом. Тест использует обжарщика из базы, создаёт и удаляет собственный сорт, проверяет `409` при сохранении второй формы и сверяет цену и остаток через свежую форму.

Проверку одновременного удаления обжарщика и добавления сорта запустить на стенде Compose из каталога лабораторной. Тест ждёт, пока PostgreSQL заблокирует удаление, затем завершает вставку и проверяет `409` и наличие обеих записей. По окончании он удаляет свои тестовые записи.

```text
docker compose cp tests/RoasterDeleteRaceTest.java app:/tmp/RoasterDeleteRaceTest.java
docker compose exec -T app java -cp /opt/catalog/postgresql.jar /tmp/RoasterDeleteRaceTest.java
```

Для проверки числовых полей выполнить `java tests/NumericFormTest.java` после запуска каталога. Тест проверяет ввод целых в экспоненциальной записи, отказ при дробных и выходящих за диапазон значениях и ошибки в ответной форме.

![Список сортов кофе в каталоге Jakarta EE](screenshots/catalog.png)
