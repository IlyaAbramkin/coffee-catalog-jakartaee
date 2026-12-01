# Запуск практики №4 на Windows

Понадобятся JDK 21, Maven, PostgreSQL и GlassFish 7.1.1 из ZIP **Jakarta EE Platform, 10**. Открой [админ-консоль GlassFish](http://localhost:4848) после запуска домена.

## 1. Подготовить PostgreSQL

Используй базу `coffee_catalog` и роль `coffee_app` из №1. Для пустой базы сначала выполни [db/init.sql](db/init.sql) по [инструкции №1](../01-jakartaee/SETUP.md).

1. В **Resources → JDBC → JDBC Connection Pools** открой `CoffeeCatalogPool` и нажми **Ping**. Если пула ещё нет, создай его по инструкции №1. Выбери тип `javax.sql.DataSource` и класс `org.postgresql.ds.PGSimpleDataSource`. Укажи `serverName=localhost`, `portNumber=5432`, `databaseName=coffee_catalog`, `user=coffee_app` и пароль этой роли. JAR-драйвер PostgreSQL должен лежать в `glassfish/domains/domain1/lib`. После копирования драйвера перезапусти домен.
2. В **Resources → JDBC → JDBC Resources** проверь, что `jdbc/CoffeeCatalog` указывает на `CoffeeCatalogPool`. Если ресурса нет, добавь его через **New**. [Справка GlassFish по JDBC](https://glassfish.org/docs/7.1.1/administration-guide.html#administering-database-connectivity)
3. Из папки `04-jms` выполни [db/audit.sql](db/audit.sql). Он добавит таблицу журнала к имеющемуся каталогу.

```powershell
$psql = 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
& $psql -h localhost -U coffee_app -d coffee_catalog -v ON_ERROR_STOP=1 -f .\db\audit.sql
```

Для записи в PostgreSQL и отправки события в одной транзакции подходит стандартная настройка GlassFish `use-last-agent-optimization=true`. Если её меняли, проверь **Configurations → server-config → Transaction Service**. [Справка GlassFish по транзакциям](https://glassfish.org/docs/7.1.1/administration-guide.html#about-transactions)

## 2. Создать JMS-ресурсы

1. Открой **Resources → JMS Resources → Connection Factories → New**. Введи **JNDI Name** `jms/CoffeeCatalogConnectionFactory` и выбери **Resource Type** `jakarta.jms.ConnectionFactory`. Нажми **OK**.
2. Открой **Resources → JMS Resources → Destination Resources → New**. Введи **JNDI Name** `jms/CoffeeCatalogChanges` и **Physical Destination Name** `CoffeeCatalogChanges`. Выбери **Resource Type** `jakarta.jms.Topic` и нажми **OK**.
3. Физический Topic появится при первом обращении приложения. После развёртывания его можно увидеть на вкладке **JMS Physical Destinations** страницы **server (Admin Server)**. [Справка GlassFish по JMS](https://glassfish.org/docs/7.1.1/administration-guide.html#administering-jms-physical-destinations)

Если консоль выдаёт ошибку при создании JMS-ресурсов, проверь, что GlassFish полностью распакован. Файл адаптера JMS должен быть доступен по пути `glassfish/lib/install/applications/jmsra/META-INF/ra.xml`.

Topic позволяет обработчику журнала и обработчику писем получить одно и то же событие. В Queue за сообщение конкурировали бы оба обработчика, и оно досталось бы только одному. Событие передаётся как `TextMessage` с JSON. В нём легко проверить тип операции, ID записи и значения полей.

## 3. Запустить Mailpit и настроить почту

Скачай ZIP Mailpit для Windows, распакуй и выполни из его папки. Оставь этот PowerShell открытым. [Установка Mailpit](https://mailpit.axllent.org/docs/install/)

```powershell
.\mailpit.exe --smtp 127.0.0.1:1025 --listen 127.0.0.1:8025
```

В админ-консоли открой **Resources → Jakarta Mail Sessions → New**. Заполни поля.

| Поле | Значение |
| --- | --- |
| JNDI Name | `mail/CoffeeCatalog` |
| Mail Host | `127.0.0.1` |
| Default User | `coffee` |
| Default Sender Address | `coffee@catalog.test` |
| Transport Protocol | `smtp` |

В **Additional Properties** добавь строки и нажми **OK**.

| Свойство | Значение |
| --- | --- |
| `mail-smtp-port` | `1025` |
| `mail-smtp-auth` | `false` |
| `mail-smtp-starttls-enable` | `false` |
| `mail-coffee-recipient` | `alerts@catalog.test` |

Если адресов несколько, перечисли их через запятую в `mail-coffee-recipient`. GlassFish преобразует дефисы в именах этих свойств в точки перед передачей почтовой сессии. Письма можно открыть в [Mailpit](http://127.0.0.1:8025). [Справка GlassFish по почтовым свойствам](https://glassfish.org/docs/7.1.1/application-deployment-guide.html#mail-resource)

## 4. Развернуть WAR

1. Из папки `04-jms` выполни `mvn clean package`.
2. В админ-консоли выбери **Applications → Deploy → Packaged File to Be Uploaded to the Server**. Загрузи `target\coffee-catalog-jms.war`, в **Context Root** укажи `coffee-catalog-jms` и нажми **OK**.
3. Открой [JSP-каталог](http://localhost:8080/coffee-catalog-jms/). Для проверки через REST используй [примеры из №3](../03-rest/SETUP.md), заменив в адресе `coffee-catalog-rest` на `coffee-catalog-jms`.

## 5. Проверить журнал и правило отправки

1. Добавь тестового обжарщика и тестовый сорт с остатком 5 пачек.
2. Поменяй остаток с 5 на 4. В Mailpit должно появиться письмо «Мало кофе на складе» с названием сорта и обоими значениями остатка.
3. Поменяй остаток с 4 на 3. Это изменение появится в журнале. Письмо по этому сорту должно остаться одно.
4. Удали тестовый сорт и обжарщика. В журнале будут записи о создании, изменениях и удалении.

Выполни запрос в pgAdmin или `psql`.

```sql
SELECT created_at, operation, entity_type, entity_id, details
FROM catalog_audit
ORDER BY id DESC;
```
