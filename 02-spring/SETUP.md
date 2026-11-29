# Практика №2. Каталог кофе на Spring

Каталог позволяет просматривать, добавлять, редактировать и удалять обжарщиков и сорта кофе. Модель и SQL взяты из практики №1.

- Контроллеры Spring MVC принимают запросы, а Thymeleaf выводит списки и формы.
- Spring Beans с аннотацией `@Service` проверяют данные и сохраняют изменения.
- Репозитории Spring Data JPA работают с сущностями через Hibernate и PostgreSQL.

Spring Boot настраивает подключение к базе и запускает встроенный веб-сервер. Благодаря этому в проекте достаточно указать параметры подключения и написать классы для трёх слоёв.

## 1. Подготовить базу

Понадобятся JDK 21, Maven и запущенный PostgreSQL 17. Открой PowerShell в папке проекта. Если PostgreSQL установлен в другую папку, поправь путь к `psql.exe`.

```powershell
$psql = 'C:\Program Files\PostgreSQL\17\bin\psql.exe'
& $psql -h localhost -U postgres -d postgres
```

Создай отдельную базу для Spring. Владелец базы — роль `coffee_app` из практики №1.

```text
CREATE DATABASE coffee_catalog_spring OWNER coffee_app;
\q
```

Один раз выполни [SQL-скрипт](db/init.sql) в пустой базе. Он создаст таблицы и добавит примеры.

```powershell
$env:PGCLIENTENCODING = 'UTF8'
& $psql -h localhost -U coffee_app -d coffee_catalog_spring -v ON_ERROR_STOP=1 -f .\db\init.sql
```

## 2. Запустить приложение

В PowerShell 7.2 или новее введи пароль роли `coffee_app` и запусти проект.

```powershell
$env:COFFEE_DB_PASSWORD = Read-Host -Prompt 'Пароль роли coffee_app' -MaskInput
mvn spring-boot:run
```

Открой [каталог на порту 8081](http://localhost:8081). На этом порту он может работать одновременно с первой практикой.

По умолчанию приложение подключается к `jdbc:postgresql://localhost:5432/coffee_catalog_spring` с пользователем `coffee_app`. Если параметры отличаются, перед запуском задай `COFFEE_DB_URL` и `COFFEE_DB_USER`.

Чтобы запустить собранный JAR, выполни эти команды в PowerShell, где задан пароль. Если приложение уже запущено, останови его сочетанием `Ctrl+C`.

```powershell
mvn clean package
java -jar .\target\coffee-catalog-spring.jar
```

## 3. Проверить каталог

1. В [списке обжарщиков](http://localhost:8081/roasters) добавь обжарщика и поменяй его город.
2. В [списке сортов кофе](http://localhost:8081/coffee-sorts) добавь сорт для этого обжарщика. Затем поменяй цену и остаток.
3. Попробуй удалить обжарщика, пока у него есть сорт. Каталог должен показать сообщение и сохранить запись. Удали сорт и повтори удаление обжарщика.
