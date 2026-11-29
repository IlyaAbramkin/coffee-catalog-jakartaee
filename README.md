# Практика №1. Обжарщики и сорта кофе

## Краткий отчёт

Цель работы — написать приложение на Jakarta EE и развернуть его на GlassFish. Получился каталог, в котором можно просматривать, добавлять, редактировать и удалять обжарщиков и сорта кофе. У одного обжарщика может быть несколько сортов.

JSP показывают списки и формы. Сервлеты принимают запросы и вызывают EJB-сервисы. Сервисы проверяют данные и работают с PostgreSQL через JPA. Схема базы и начальные записи находятся в [SQL-скрипте](db/init.sql).

### Что проверено

- Maven собрал `target/coffee-catalog.war`. SQL-скрипт создал таблицы и добавил начальные записи.
- WAR развёрнут на GlassFish через локальный административный API. Запросами к веб-интерфейсу проверены просмотр, добавление, редактирование и удаление записей обоих типов.
- При неверных данных форма показывает сообщение об ошибке. Чтобы удалить обжарщика, нужно сначала удалить или перенести его сорта.

## Запуск на Windows

### Что установить

- [Microsoft Build of OpenJDK 21 для Windows](https://learn.microsoft.com/en-us/java/openjdk/download#openjdk-21). Укажи папку JDK в `JAVA_HOME` и добавь её папку `bin` в `Path`.
- [Maven 3.9.x](https://maven.apache.org/download.cgi). Распакуй ZIP и добавь его папку `bin` в `Path`. В новом PowerShell проверь `java -version` и `mvn -v`.
- [PostgreSQL 17 для Windows](https://www.postgresql.org/download/windows/). При установке задай пароль пользователя `postgres` и оставь стандартный порт `5432`.
- [GlassFish 7.1.1](https://glassfish.org/download_gf7.html). Выбери ZIP **Jakarta EE Platform, 10**. Распакуй его, например, в `C:\tools`, чтобы сервер оказался в `C:\tools\glassfish7\glassfish`.

### 1. Создать и заполнить базу

Открой PowerShell в папке проекта. Если PostgreSQL установлен в другую папку, поправь путь к `psql.exe`.

```powershell
$psql = 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
& $psql -h localhost -U postgres -d postgres
```

Создай пользователя приложения и базу. Команда `\password` попросит придумать и повторить пароль для `coffee_app`.

```text
CREATE ROLE coffee_app LOGIN;
\password coffee_app
CREATE DATABASE coffee_catalog OWNER coffee_app;
\q
```

При первом запуске выполни [SQL-скрипт](db/init.sql) в пустой базе. Он создаст таблицы и добавит примеры.

```powershell
$env:PGCLIENTENCODING = 'UTF8'
& $psql -h localhost -U coffee_app -d coffee_catalog -v ON_ERROR_STOP=1 -f .\db\init.sql
```

### 2. Запустить GlassFish

Скачай [JAR-драйвер pgJDBC](https://jdbc.postgresql.org/download/) и положи его в `C:\tools\glassfish7\glassfish\domains\domain1\lib`. Если сервер уже запущен, останови его командой `asadmin.bat stop-domain domain1` из папки `glassfish\bin` и запусти заново. [Документация GlassFish о драйверах JDBC](https://glassfish.org/docs/7.1.1/administration-guide.html#making-the-jdbc-driver-jar-files-accessible)

```powershell
& 'C:\tools\glassfish7\glassfish\bin\asadmin.bat' start-domain domain1
```

Открой [админ-консоль GlassFish](http://localhost:4848).

### 3. Настроить подключение в админ-консоли

1. Открой **Resources → JDBC → JDBC Connection Pools → New**.
2. В **Pool Name** укажи `CoffeeCatalogPool`, в **Resource Type** — `javax.sql.DataSource`, в **Database Driver Vendor** — `Postgresql`. Нажми **Next**.
3. Проверь **Datasource Classname**. Должно быть `org.postgresql.ds.PGSimpleDataSource`. В **Additional Properties** укажи следующие значения.

   | Свойство | Значение |
   | --- | --- |
   | `serverName` | `localhost` |
   | `portNumber` | `5432` |
   | `databaseName` | `coffee_catalog` |
   | `user` | `coffee_app` |
   | `password` | Пароль пользователя `coffee_app` |

4. Нажми **Finish**, открой созданный пул и нажми **Ping**. При ошибке проверь, запущен ли PostgreSQL, и сравни настройки с теми, с которыми подключался через `psql`.
5. Открой **Resources → JDBC → JDBC Resources → New**. Укажи **JNDI Name** `jdbc/CoffeeCatalog`, выбери **Pool Name** `CoffeeCatalogPool` и нажми **OK**. [Документация GlassFish о подключении PostgreSQL](https://glassfish.org/docs/7.1.1/administration-guide.html#postgresql-type-4-driver)

### 4. Собрать и развернуть приложение

1. В папке проекта выполни `mvn clean package`.
2. В админ-консоли открой **Applications → Deploy → Packaged File to Be Uploaded to the Server**. Выбери `target\coffee-catalog.war`, проверь, что **Context Root** указан как `coffee-catalog`, и нажми **OK**. [Руководство GlassFish по развёртыванию через админ-консоль](https://glassfish.org/docs/7.1.1/quick-start-guide.html#to-deploy-the-sample-application-by-using-the-administration-console)
3. Открой [список обжарщиков](http://localhost:8080/coffee-catalog/roasters) и [список сортов](http://localhost:8080/coffee-catalog/coffee-sorts). Добавь обжарщика и сорт, поменяй город обжарщика, цену и остаток сорта, затем удали сорт и обжарщика. Если у обжарщика ещё есть сорта, приложение покажет сообщение и оставит его в списке.
