# №2. Spring

Здесь тот же каталог, что и в первой работе. Формы отрисовывает Thymeleaf. Spring MVC передаёт данные сервису с `@Service`, а тот сохраняет их через Spring Data JPA и Hibernate. У сорта можно поменять обжарщика прямо в форме редактирования.

## Запуск в Docker Compose

Все команды выполняются из каталога `02-spring`. База создаётся при первом запуске.

```powershell
docker compose up --build --wait --wait-timeout 120
```

Открыть [каталог](http://127.0.0.1:8081/). Команда `docker compose down` останавливает стенд. PostgreSQL хранит данные в именованном томе.

## Запуск с локальной PostgreSQL

Нужна база PostgreSQL `coffee_catalog_spring` с владельцем `coffee_app`. Для пустой базы задать `PGCLIENTENCODING` со значением `UTF8` и запустить `psql -h localhost -U coffee_app -d coffee_catalog_spring -f db/init.sql`.

Задать в окружении переменную `COFFEE_DB_PASSWORD` с паролем роли. Выполнить `mvn spring-boot:run` и открыть [каталог](http://localhost:8081/).

Для запуска из JAR подойдут `mvn clean package` и `java -jar target/coffee-catalog-spring.jar`.

## Обновление существующей базы

Перед запуском приложения на базе, созданной до появления версий записей, применить миграцию. Команды для Compose выполняются в PowerShell.

```powershell
docker compose stop app
docker compose up --wait postgres
Get-Content -Raw db/migrations/001-add-entity-versions.sql | docker compose exec -T postgres psql -U coffee_app -d coffee_catalog_spring -v ON_ERROR_STOP=1
docker compose up --build --wait --wait-timeout 120
```

Для локальной PostgreSQL выполнить `psql -h localhost -U coffee_app -d coffee_catalog_spring -v ON_ERROR_STOP=1 -f db/migrations/001-add-entity-versions.sql`.

## Сквозная проверка устаревшей формы

На запущенном тестовом каталоге выполнить `java tests/StaleEditTest.java` с JDK 21. Для другого адреса передать URL каталога первым аргументом. Тест создаёт и удаляет собственные записи, проверяет `409` для устаревшей формы сорта и обжарщика, сверяет сохранённые значения и повторяет сохранение из свежей формы.

## Сквозная проверка удаления обжарщика

На тестовом стенде Compose выполнить `java tests/RoasterDeleteRaceTest.java` из каталога `02-spring` с JDK 21. Для стенда, запущенного с `docker compose -p`, задать то же имя проекта в `COMPOSE_PROJECT_NAME`. При другом HTTP-порте передать полный URL раздела `/roasters` первым аргументом.

Тест дожидается блокировки удаления в PostgreSQL, завершает вставку сорта и проверяет `409` и наличие обеих записей. Затем он проверяет отказ для обжарщика с уже привязанным сортом и успешное удаление после удаления сорта. Тест удаляет собственные записи.

## Сквозная проверка форм

На запущенном тестовом каталоге выполнить `java tests/FormValidationTest.java` с JDK 21. Для другого адреса передать URL каталога первым аргументом. Тест проверяет сообщения у полей, сохранение введённых значений и версии после отказа, создание сорта с нулевым остатком и смену его обжарщика.

## Проверка обязательной связи в JPA

Тест проверяет обязательность обжарщика по метамодели Hibernate и отображение столбца `roaster_id` в собранном JAR. На запущенном стенде Compose выполнить из каталога `02-spring` с JDK 21.

```powershell
New-Item -ItemType Directory -Force target/mapping-test | Out-Null
docker compose cp app:/opt/catalog/app.jar target/mapping-test/app.jar
Push-Location target/mapping-test
try {
    jar --extract --file app.jar BOOT-INF/lib BOOT-INF/classes
    java --class-path 'BOOT-INF/classes;BOOT-INF/lib/*' ../../tests/RoasterMappingTest.java
} finally {
    Pop-Location
}
```

![Форма редактирования сорта кофе в Spring-каталоге](screenshots/spring-form.png)
