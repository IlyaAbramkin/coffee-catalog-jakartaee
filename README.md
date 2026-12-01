# Каталог кофе

В каталоге можно добавить обжарщика, привязать к нему сорта кофе и менять их цену и остаток. Сначала каталог работает через обычные формы. В №3 к нему добавляется REST API, а в №4 появляется журнал изменений и уведомление о низком остатке.

Команды запуска и скриншоты есть в README каждой практики.

- [№1. Jakarta EE](01-jakartaee/README.md) - формы на JSP и сохранение через JPA.
- [№2. Spring](02-spring/README.md) - тот же каталог на Spring Boot со своей базой.
- [№3. REST](03-rest/README.md) - запросы в JSON и XML, просмотр XML через XSLT в Firefox.
- [№4. JMS](04-jms/README.md) - журнал операций в PostgreSQL и письма в Mailpit.

Для запуска нужны JDK 21, Maven и PostgreSQL. Для №1, №3 и №4 нужен GlassFish 7.1.1 (Jakarta EE Platform 10).

![Список сортов кофе в каталоге из №1](01-jakartaee/screenshots/catalog.png)
