# Docker Compose для лабораторных работ

Предлагаемый вариант запуска — отдельный `compose.yaml` в каталоге каждой работы. У каждой лабораторной свой Compose-проект, сеть и том PostgreSQL. Так любую работу можно развернуть с её моделью и начальными данными. Сервлеты, EJB и JPA в работах на Jakarta EE по-прежнему собираются в один WAR для GlassFish. [Общее задание ЛР1](../assignments/01-jakartaee.md#общее-задание)

| Работа | Контейнеры | Инициализация PostgreSQL |
| --- | --- | --- |
| [ЛР1. Jakarta EE](../../01-jakartaee/README.md) | GlassFish и PostgreSQL | [init.sql](../../01-jakartaee/db/init.sql) |
| [ЛР2. Spring](../../02-spring/README.md) | Spring Boot и PostgreSQL | [init.sql](../../02-spring/db/init.sql) |
| [ЛР3. REST](../../03-rest/README.md) | GlassFish и PostgreSQL | [init.sql](../../03-rest/db/init.sql) |
| [ЛР4. JMS](../../04-jms/README.md) | GlassFish, PostgreSQL и Mailpit | [init.sql](../../04-jms/db/init.sql), затем [audit.sql](../../04-jms/db/audit.sql) |

В сети Compose приложение обращается к PostgreSQL по `postgres:5432`, а GlassFish в ЛР4 отправляет почту на `mailpit:1025`, если сервисы названы `postgres` и `mailpit`. У каждого стенда можно задать свой HTTP-порт на хосте, чтобы запускать работы одновременно. [Сеть Docker Compose](https://docs.docker.com/compose/how-tos/networking/)

## Развёртывание для защиты

В ЛР1 начать с запуска GlassFish и PostgreSQL через Compose, затем открыть консоль GlassFish с хоста, проверить JDBC-пул и загрузить WAR через `Applications → Deploy`. Этот сценарий соответствует требованию о развёртывании через консоль администратора и позволяет показать работу с ней. Для автоматического запуска можно добавить настройку ресурсов и развёртывание через `asadmin` или конфигурацию GlassFish. Доступ к веб-консоли нужно проверить из браузера на хосте. Если GlassFish считает такой доступ удалённым, для администрирования понадобятся `secure admin` и учётная запись с паролем. [Общее задание ЛР1](../assignments/01-jakartaee.md#общее-задание) · [Пункт 1 ЛР1](../assignments/01-jakartaee.md#задание-1) · [Руководство по развёртыванию GlassFish](https://glassfish.org/docs/7.1.1/application-deployment-guide.html) · [Руководство по безопасности GlassFish](https://glassfish.org/docs/7.1.1/security-guide.html)

В ЛР2 остаётся исполняемый Spring Boot JAR. В ЛР3 сохраняются JAX-RS, JSON/XML и XSLT. В ЛР4 JMS Topic, фабрика соединений и MDB остаются в GlassFish, а Mailpit принимает SMTP-письма для демонстрации. [Пп. 2–4 ЛР2](../assignments/02-spring.md#задание-2) · [Пп. 3–5 ЛР3](../assignments/03-rest.md#задание-3) · [Пп. 2–6 ЛР4](../assignments/04-jms.md#задание-2)

## Что улучшить в первую очередь

1. **Воспроизводимая сборка.** Зафиксировать проверенные версии JDK, GlassFish, PostgreSQL, JDBC-драйвера и Mailpit там, где они используются. Собирать WAR или JAR на этапе с Maven, затем копировать артефакт в образ со средой выполнения. [Многоэтапная сборка Docker](https://docs.docker.com/build/building/multi-stage/)
2. **Готовность сервисов.** Проверять PostgreSQL через `pg_isready` по TCP и запускать зависимый сервис после `service_healthy`. Отдельно проверять HTTP после развёртывания WAR или старта Spring Boot, чтобы отличать готовность контейнера от готовности каталога. [Порядок запуска в Compose](https://docs.docker.com/compose/how-tos/startup-order/)
3. **Сохранность данных.** Хранить БД в именованном томе. Скрипты в `/docker-entrypoint-initdb.d` выполняются при пустом каталоге данных. Для изменения существующей схемы, например добавления версии при редактировании в ЛР1, предусмотреть версионированный SQL и проверить обновление уже заполненной базы. В инструкции выделить `docker compose down -v` как сброс данных. [Улучшения ЛР1](01-jakartaee.md) · [Инициализация официального образа PostgreSQL](https://hub.docker.com/_/postgres#initialization-scripts) · [Поведение `docker compose down`](https://docs.docker.com/reference/cli/docker/compose/down/)
4. **Настройки и доступ.** Описать переменные в `.env.example` с заглушками, локальный файл с паролями исключить из Git, а реальные значения для контейнеров при необходимости передавать через Compose secrets. Административную консоль и интерфейс Mailpit публиковать для доступа с локального хоста. PostgreSQL доступен приложению во внутренней сети Compose, а порт на хосте нужен только для внешнего клиента. [Секреты Compose](https://docs.docker.com/compose/how-tos/use-secrets/) · [Сеть Docker Compose](https://docs.docker.com/compose/how-tos/networking/)
5. **Проверки после запуска.** Проверять конфигурацию командой `docker compose config --quiet`. На чистом стенде прогонять минимальный сценарий каждой работы, затем повторять запуск с тем же томом и проверять сохранность данных. После стабилизации сценариев их можно запускать в CI. [Проверка конфигурации Compose](https://docs.docker.com/reference/cli/docker/compose/config/)

| Работа | Минимальная проверка после развёртывания |
| --- | --- |
| ЛР1 | Добавить и отредактировать сорт, проверить отказ при удалении обжарщика с сортами, перенести сорт и удалить освобождённого обжарщика. |
| ЛР2 | Создать, отредактировать и удалить запись через формы Spring MVC и проверить результат в PostgreSQL. |
| ЛР3 | Создать или обновить запись в JSON и XML, проверить чтение в обоих форматах и переход по ссылке из HTML, полученного через XSLT. |
| ЛР4 | Изменить остаток с пяти пачек до четырёх, дождаться строки в `catalog_audit` и письма в Mailpit. [Условие отправки](../../04-jms/src/main/java/coffee/catalog/jms/StockMailListener.java#L32) |
